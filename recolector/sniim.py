"""Recolector de precios de frutas y hortalizas del SNIIM.

Descarga los precios de mayoreo (pesos por kilogramo calculado) de todas las
centrales de abasto de recolector/mercados.json y genera:

  data/mercados/<id>.json   historial semanal (52 semanas) de un mercado
  data/indice.json          lista de mercados, catálogo de productos y último
                            precio de cada producto en cada mercado

Fuentes:
  * frutas: frutas, hortalizas y chiles (diario).
  * huevo:  huevo blanco y rojo, de la sección pecuaria del SNIIM (semanal, mismos ids de mercado).
  * pollo:  pollo entero, pechuga y pierna/muslo de los centros de distribución de pollo (diario). Solo hay
            6 regiones; cada central de abasto a menos de RADIO_POLLO_KM de una región toma sus precios
            como referencia (calidad "Ref. <región>").

Uso:
    python recolector/sniim.py                        # últimas 3 semanas (uso semanal)
    python recolector/sniim.py --desde 2025-11-03     # carga histórica
    python recolector/sniim.py --mercados 150 151     # solo algunos mercados
    python recolector/sniim.py --desde 2025-11-17 --fuentes huevo   # solo el historial de huevo
    python recolector/sniim.py --desde 2025-11-17 --fuentes pollo   # solo el historial de pollo
"""

from __future__ import annotations

import argparse
import json
import re
import statistics
import sys
import time
import unicodedata
from collections import defaultdict
from datetime import date, datetime, timedelta, timezone
from pathlib import Path

import requests
from bs4 import BeautifulSoup

RAIZ = Path(__file__).resolve().parent.parent
CATALOGO_MERCADOS = RAIZ / "recolector" / "mercados.json"
DIR_MERCADOS = RAIZ / "data" / "mercados"
INDICE = RAIZ / "data" / "indice.json"

URL_RESULTADOS = (
    "http://www.economia-sniim.gob.mx/nuevo/Consultas/MercadosNacionales/"
    "PreciosDeMercado/Agricolas/ResultadosConsultaFechaFrutasYHortalizas.aspx"
)

URL_HUEVO = "http://www.economia-sniim.gob.mx/SNIIM-Pecuarios-Nacionales/e_Hue.asp"
URL_POLLO_ENTERO = "http://www.economia-sniim.gob.mx/SNIIM-Pecuarios-Nacionales/e_Ent.asp"
URL_POLLO_PIEZAS = "http://www.economia-sniim.gob.mx/SNIIM-Pecuarios-Nacionales/e_Pza.asp"

# Regiones con precios de pollo: prefijo del encabezado del SNIIM -> (nombre, lat, lon).
REGIONES_POLLO = {
    "D.F.": ("Ciudad de México", 19.43, -99.13),
    "Qro.": ("Querétaro", 20.59, -100.39),
    "Dgo.": ("Durango", 24.02, -104.66),
    "Nay": ("Nayarit", 21.50, -104.89),
    "Zac": ("Zacatecas", 22.77, -102.58),
    "B.C.S": ("La Paz", 24.14, -110.31),
}
RADIO_POLLO_KM = 200

TAMANO_BLOQUE_DIAS = 31      # días por petición en cargas históricas
SEMANAS_GUARDADAS = 52
SEMANAS_VIGENCIA = 4         # un precio más viejo que esto no entra al índice
SEMANAS_CENTRAL_VIGENTE = 8  # una central sin datos en este tiempo sale del índice (seguía apareciendo vacía)
# Precio atípico: más de ATIPICO_FACTOR veces (o menos de 1/ATIPICO_FACTOR) la mediana nacional del mismo
# producto, en la misma unidad, esa semana. Suelen ser errores de captura en la fuente.
ATIPICO_FACTOR = 5.0
ATIPICO_MIN_MERCADOS = 3     # con menos centrales que esto no hay mediana nacional confiable
ATIPICO_FACTOR_PROPIO = 3.0  # además debe salirse de la historia de esa central: un precio siempre bajo
                             # (nopal en el centro del país, rábano por manojo) es real, no un error
DUDOSO_FACTOR = 4.0          # último precio a más de esto de la mediana nacional: "dato dudoso" en la app
VERSION = 2


# ---------------------------------------------------------------- descarga

def descargar(mercado_id: str, inicio: date, fin: date, sesion: requests.Session) -> list[dict]:
    """Todas las filas de un mercado entre dos fechas (inclusive)."""
    params = {
        "fechaInicio": inicio.strftime("%d/%m/%Y"),
        "fechaFinal": fin.strftime("%d/%m/%Y"),
        "ProductoId": "-1",
        "OrigenId": "-1",
        "Origen": "Todos",
        "DestinoId": mercado_id,
        "Destino": "",
        "PreciosPorId": "2",           # 2 = Kilogramo (calculado)
        "RegistrosPorPagina": "10000",
    }
    for intento in range(3):
        try:
            r = sesion.get(URL_RESULTADOS, params=params, timeout=120)
            r.raise_for_status()
            return parsear(r.content)
        except requests.RequestException as e:
            print(f"  aviso: intento {intento + 1} falló ({e})", file=sys.stderr)
            time.sleep(5 * (intento + 1))
    raise RuntimeError(f"No se pudo descargar mercado {mercado_id} {inicio}..{fin}")


def _num(texto: str) -> float | None:
    try:
        return float(texto.replace("$", "").replace(",", "").strip())
    except ValueError:
        return None


def unidad_de(presentacion: str) -> str:
    """"kg" o "pz" según la presentación comercial del SNIIM.

    Aun pidiendo "Kilogramo (calculado)", el SNIIM no puede pasar a kilos lo que se vende por pieza: para
    "Ciento", "Docena", "Pieza", "Caja de 24 pzas."... devuelve el precio de UNA pieza. "Caja de 13 kg.",
    "Kilogramo", "Arpilla de 25 kg"... sí son kilos. Sin presentación (huevo, pollo) se asume kilo.
    """
    p = presentacion.lower()
    if not p or re.search(r"kg|kilo", p):
        return "kg"
    return "pz"


def parsear(html: bytes) -> list[dict]:
    soup = BeautifulSoup(html, "html.parser")
    tabla = soup.find("table", id="tblResultados")
    if tabla is None:
        return []

    filas: list[dict] = []
    categoria = ""
    encabezado: list[str] | None = None
    for tr in tabla.find_all("tr"):
        celdas = [c.get_text(" ", strip=True) for c in tr.find_all(["td", "th"])]
        if not celdas:
            continue
        if encabezado is None and "Fecha" in celdas:
            encabezado = celdas
            continue
        if len(celdas) == 1:          # fila de categoría: "Frutas", "Hortalizas"...
            categoria = celdas[0]
            continue
        if encabezado is None or len(celdas) != len(encabezado):
            continue

        d = dict(zip(encabezado, celdas))
        try:
            fecha = datetime.strptime(d["Fecha"], "%d/%m/%Y").date()
        except (KeyError, ValueError):
            continue
        frec = _num(d.get("Precio Frec", ""))
        if frec is None or frec <= 0:
            continue
        filas.append({
            "fecha": fecha,
            "categoria": categoria,
            "producto": d.get("Producto", ""),
            "calidad": d.get("Calidad", ""),
            "unidad": unidad_de(d.get("Presentación", "")),
            "min": _num(d.get("Precio Mín", "")),
            "max": _num(d.get("Precio Max", "")),
            "frec": frec,
        })
    return filas


def descargar_huevo(mercado_id: str, inicio: date, fin: date, sesion: requests.Session) -> list[dict]:
    """Huevo blanco y rojo (sección pecuaria, una consulta por mes), en el mismo formato que parsear()."""
    filas: list[dict] = []
    mes = date(inicio.year, inicio.month, 1)
    while mes <= fin:
        params = {"prod": "0", "destino": mercado_id, "sem": "0", "mes": str(mes.month), "anio": str(mes.year)}
        html = None
        for intento in range(3):
            try:
                r = sesion.get(URL_HUEVO, params=params, timeout=60)
                r.raise_for_status()
                html = r.content.decode("latin-1")
                break
            except requests.RequestException as e:
                print(f"  aviso huevo: intento {intento + 1} falló ({e})", file=sys.stderr)
                time.sleep(5 * (intento + 1))
        if html is not None:
            for tr in BeautifulSoup(html, "html.parser").find_all("tr"):
                c = [x.get_text(" ", strip=True) for x in tr.find_all("td")]
                # Fecha | Producto | Presentación | Frecuente | Mínimo | Máximo
                if len(c) != 6 or not re.fullmatch(r"\d{2}/\d{2}/\d{4}", c[0]):
                    continue
                # Algunas centrales reportan también el precio de menudeo: antes se mezclaba con el de mayoreo
                # (mediana de los dos) y la app le volvía a sumar el margen de menudeo.
                if slug(c[2]) != "mayoreo":
                    continue
                fecha = datetime.strptime(c[0], "%d/%m/%Y").date()
                frec = _num(c[3])
                if not (inicio <= fecha <= fin) or frec is None or frec <= 0:
                    continue
                filas.append({
                    "fecha": fecha, "categoria": "Huevo", "producto": c[1], "calidad": "",
                    "min": _num(c[4]), "max": _num(c[5]), "frec": frec,
                })
        mes = date(mes.year + (mes.month == 12), mes.month % 12 + 1, 1)
        time.sleep(0.5)
    return filas


def _meses(inicio: date, fin: date):
    """(año, mes, día inicial, día final) de cada mes entre dos fechas."""
    mes = date(inicio.year, inicio.month, 1)
    while mes <= fin:
        siguiente = date(mes.year + (mes.month == 12), mes.month % 12 + 1, 1)
        ultimo = min(siguiente - timedelta(days=1), fin)
        yield mes.year, mes.month, max(mes, inicio).day, ultimo.day
        mes = siguiente


def _pagina_pecuaria(url: str, params: dict, sesion: requests.Session) -> BeautifulSoup | None:
    for intento in range(3):
        try:
            r = sesion.get(url, params=params, timeout=90)
            r.raise_for_status()
            return BeautifulSoup(r.content.decode("latin-1"), "html.parser")
        except requests.RequestException as e:
            print(f"  aviso pollo: intento {intento + 1} falló ({e})", file=sys.stderr)
            time.sleep(5 * (intento + 1))
    return None


def _region(celdas: list[str]) -> str | None:
    """Si la fila es el encabezado de un destino ("D.F. : Centro de distribución Becerra"), su región."""
    if len(celdas) != 1:
        return None
    for prefijo, (nombre, _, _) in REGIONES_POLLO.items():
        if celdas[0].startswith(prefijo):
            return nombre
    return None


def descargar_pollo(inicio: date, fin: date, sesion: requests.Session) -> dict[str, list[dict]]:
    """{región: filas} de pollo entero (mediana de marcas por día), pechuga y pierna/muslo."""
    entero: dict[tuple[str, date], list[float]] = defaultdict(list)
    filas: dict[str, list[dict]] = defaultdict(list)
    for anio, mes, d1, d2 in _meses(inicio, fin):
        comunes = {"del": f"{d1:02d}", "al": f"{d2:02d}", "mes": str(mes), "anio": str(anio), "RegPag": "5000"}
        # Pollo entero: una fila por marca y día.
        soup = _pagina_pecuaria(URL_POLLO_ENTERO, {"prod": "P01", "origen": "0", "destino": "0", **comunes}, sesion)
        region = None
        for tr in soup.find_all("tr") if soup else []:
            c = [x.get_text(" ", strip=True) for x in tr.find_all("td")]
            region = _region(c) or region
            # Fecha | Producto | Marca | Origen | Peso en pie | Peso en canal | Precio
            if region and len(c) == 7 and c[1] == "Pollo entero" and re.fullmatch(r"\d{2}/\d{2}/\d{4}", c[0]):
                precio = _num(c[6])
                if precio:
                    entero[(region, datetime.strptime(c[0], "%d/%m/%Y").date())].append(precio)
        # Piezas: una fila por día con mín/máx/frec de pechuga, pierna/muslo, retazo y vísceras.
        soup = _pagina_pecuaria(URL_POLLO_PIEZAS, {"destino": "0", **comunes}, sesion)
        region = None
        for tr in soup.find_all("tr") if soup else []:
            c = [x.get_text(" ", strip=True) for x in tr.find_all("td")]
            region = _region(c) or region
            if region and len(c) == 13 and re.fullmatch(r"\d{2}/\d{2}/\d{4}", c[0]):
                fecha = datetime.strptime(c[0], "%d/%m/%Y").date()
                for nombre, i in (("Pechuga de pollo", 1), ("Pierna y muslo de pollo", 4)):
                    frec = _num(c[i + 2])
                    if frec:
                        filas[region].append({"fecha": fecha, "producto": nombre, "min": _num(c[i]),
                                              "max": _num(c[i + 1]), "frec": frec})
        time.sleep(1)
    for (region, fecha), precios in entero.items():
        filas[region].append({"fecha": fecha, "producto": "Pollo entero", "min": min(precios),
                              "max": max(precios), "frec": statistics.median(precios)})
    for region, fs in filas.items():
        for f in fs:
            f.update({"categoria": "Pollo", "calidad": f"Ref. {region}", "id": slug(f["producto"])})
    return filas


def region_pollo(mercado: dict) -> str | None:
    """Región de pollo más cercana a la central, si está a menos de RADIO_POLLO_KM."""
    import math

    def km(lat1, lon1, lat2, lon2):
        p1, p2 = math.radians(lat1), math.radians(lat2)
        a = math.sin((p2 - p1) / 2) ** 2 + math.cos(p1) * math.cos(p2) * math.sin(math.radians(lon2 - lon1) / 2) ** 2
        return 2 * 6371 * math.asin(math.sqrt(a))

    distancias = [(km(mercado["lat"], mercado["lon"], lat, lon), nombre) for nombre, lat, lon in REGIONES_POLLO.values()]
    d, nombre = min(distancias)
    return nombre if d <= RADIO_POLLO_KM else None


# ---------------------------------------------------------------- agregados

def slug(texto: str) -> str:
    t = unicodedata.normalize("NFKD", texto).encode("ascii", "ignore").decode()
    return re.sub(r"[^a-z0-9]+", "-", t.lower()).strip("-")


def semana_iso(d: date) -> str:
    a, s, _ = d.isocalendar()
    return f"{a}-W{s:02d}"


def lunes(d: date) -> date:
    return d - timedelta(days=d.weekday())


def agregar_semanas(filas: list[dict]) -> tuple[dict, dict]:
    """Devuelve ({producto_id: {semana: datos}}, {producto_id: info})."""
    grupos: dict[tuple[str, str], list[dict]] = defaultdict(list)
    info: dict[str, dict] = {}
    for f in filas:
        pid = f.get("id") or slug(f"{f['producto']} {f['calidad']}")
        info[pid] = {"id": pid, "nombre": f["producto"], "calidad": f["calidad"], "categoria": f["categoria"]}
        grupos[(pid, semana_iso(f["fecha"]))].append(f)

    semanas: dict[str, dict] = defaultdict(dict)
    for (pid, semana), fs in grupos.items():
        # Si en la semana hubo filas por kilo y por pieza, mandan las de kilo.
        unidad = "kg" if any(f.get("unidad", "kg") == "kg" for f in fs) else "pz"
        fs = [f for f in fs if f.get("unidad", "kg") == unidad]
        mins = [f["min"] for f in fs if f["min"] is not None]
        maxs = [f["max"] for f in fs if f["max"] is not None]
        semanas[pid][semana] = {
            "semana": semana,
            "min": round(min(mins), 2) if mins else None,
            "max": round(max(maxs), 2) if maxs else None,
            "frec": round(statistics.median(f["frec"] for f in fs), 2),
            "dias": len({f["fecha"] for f in fs}),
        }
        if unidad == "pz":
            semanas[pid][semana]["u"] = "pz"
    return semanas, info


def leer_mercado(mid: str) -> tuple[dict, dict, str]:
    """Historial guardado de un mercado: ({pid: {semana: datos}}, {pid: info}, ultima_fecha)."""
    archivo = DIR_MERCADOS / f"{mid}.json"
    if not archivo.exists():
        return defaultdict(dict), {}, ""
    datos = json.loads(archivo.read_text(encoding="utf-8"))
    semanas: dict[str, dict] = defaultdict(dict)
    info = {}
    for p in datos["productos"]:
        info[p["id"]] = {k: p[k] for k in ("id", "nombre", "calidad", "categoria")}
        for s in p["semanas"]:
            semanas[p["id"]][s["semana"]] = s
    return semanas, info, datos.get("ultimaFecha", "")


def guardar_mercado(mid: str, semanas: dict, info: dict, ultima_fecha: str) -> dict:
    todas = sorted({s for ps in semanas.values() for s in ps})[-SEMANAS_GUARDADAS:]
    validas = set(todas)
    productos = []
    for pid, ps in semanas.items():
        historia = [ps[s] for s in sorted(ps) if s in validas]
        if historia:
            # La unidad del producto es la de su última semana; las semanas en otra unidad no se pueden
            # comparar con ella (la gráfica brincaría de $/pieza a $/kg) y se dejan fuera.
            unidad = historia[-1].get("u", "kg")
            historia = [h for h in historia if h.get("u", "kg") == unidad]
            productos.append({**info[pid], "unidad": unidad, "semanas": historia})
    productos.sort(key=lambda p: (p["categoria"], p["nombre"], p["calidad"]))
    salida = {
        "version": VERSION,
        "mercado": mid,
        "generado": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "ultimaFecha": ultima_fecha,
        "unidad": "MXN/kg",
        "semanas": todas,
        "productos": productos,
    }
    DIR_MERCADOS.mkdir(parents=True, exist_ok=True)
    escribir_json(DIR_MERCADOS / f"{mid}.json", salida)
    return salida


def atipicos(precios: dict[str, float]) -> set[str]:
    """Centrales cuyo precio está fuera de [mediana / ATIPICO_FACTOR, mediana × ATIPICO_FACTOR].

    [precios] es {id de central: precio} de un producto en una semana.
    """
    if len(precios) < ATIPICO_MIN_MERCADOS:
        return set()
    mediana = statistics.median(precios.values())
    return {m for m, p in precios.items() if not (mediana / ATIPICO_FACTOR <= p <= mediana * ATIPICO_FACTOR)}


def depurar_atipicos(mercados: list[dict]) -> int:
    """Quita de los archivos de cada central las semanas con precio atípico. Devuelve cuántas quitó.

    Atípico = lejos de la mediana nacional de esa semana Y lejos de la propia historia de la central.
    """
    archivos = {m["id"]: DIR_MERCADOS / f"{m['id']}.json" for m in mercados}
    datos = {mid: json.loads(a.read_text(encoding="utf-8")) for mid, a in archivos.items() if a.exists()}
    # (producto, semana) -> {central: precio}
    # Solo se comparan precios en la misma unidad: un nopal por pieza no es atípico frente a uno por kilo.
    precios: dict[tuple[str, str], dict[str, float]] = defaultdict(dict)
    for mid, d in datos.items():
        for p in d["productos"]:
            for s in p["semanas"]:
                precios[(p["id"], s["semana"] + "|" + s.get("u", "kg"))][mid] = s["frec"]
    # Mediana de toda la historia de cada producto en cada central.
    propia = {(mid, p["id"]): statistics.median(s["frec"] for s in p["semanas"])
              for mid, d in datos.items() for p in d["productos"] if p["semanas"]}

    def fuera_de_su_historia(pid: str, sem: str, mid: str) -> bool:
        m = propia[(mid, pid)]
        return not (m / ATIPICO_FACTOR_PROPIO <= precios[(pid, sem)][mid] <= m * ATIPICO_FACTOR_PROPIO)

    quitar = {(pid, sem, mid) for (pid, sem), ps in precios.items() for mid in atipicos(ps)
              if fuera_de_su_historia(pid, sem, mid)}
    for mid, d in datos.items():
        cambio = False
        for p in d["productos"]:
            antes = len(p["semanas"])
            p["semanas"] = [s for s in p["semanas"]
                            if (p["id"], s["semana"] + "|" + s.get("u", "kg"), mid) not in quitar]
            cambio |= len(p["semanas"]) != antes
        if cambio:
            d["productos"] = [p for p in d["productos"] if p["semanas"]]
            escribir_json(archivos[mid], d)
    for pid, sem, mid in sorted(quitar)[:15]:
        print(f"  atípico quitado: {pid} {sem} central {mid}: {precios[(pid, sem)][mid]} "
              f"(mediana {statistics.median(precios[(pid, sem)].values()):.2f})")
    return len(quitar)


def dudosos(ultimos: dict, unidades: dict) -> dict[str, list[str]]:
    """{producto: [centrales]} cuyo último precio está a más de DUDOSO_FACTOR de la mediana nacional
    en la misma unidad. Son precios que la central reporta así semana tras semana (no son picos, el
    filtro de atípicos no los toca) pero que casi seguro son un error de captura: betabel a $180/kg.
    """
    salida: dict[str, list[str]] = {}
    for pid, por_central in ultimos.items():
        for unidad in ("kg", "pz"):
            ps = {m: p for m, p in por_central.items() if unidades.get(pid, {}).get(m, "kg") == unidad}
            if len(ps) < ATIPICO_MIN_MERCADOS:
                continue
            med = statistics.median(ps.values())
            malos = sorted(m for m, p in ps.items() if not med / DUDOSO_FACTOR <= p <= med * DUDOSO_FACTOR)
            if malos:
                salida.setdefault(pid, []).extend(malos)
    return salida


def generar_indice(mercados: list[dict]) -> dict:
    """Catálogo + último precio por producto y mercado (para comparar y elegir mercado)."""
    hoy_iso = semana_iso(date.today() - timedelta(weeks=SEMANAS_VIGENCIA))
    corte_central = semana_iso(date.today() - timedelta(weeks=SEMANAS_CENTRAL_VIGENTE))
    productos: dict[str, dict] = {}
    ultimos: dict[str, dict[str, float]] = defaultdict(dict)
    unidades: dict[str, dict[str, str]] = defaultdict(dict)   # solo los que van por pieza
    con_datos = []
    ultima_semana = ""
    for m in mercados:
        archivo = DIR_MERCADOS / f"{m['id']}.json"
        if not archivo.exists():
            continue
        datos = json.loads(archivo.read_text(encoding="utf-8"))
        # Solo centrales con frutas u hortalizas propias: una que únicamente tiene huevo o el pollo
        # de referencia aparecería casi vacía en el selector de mercado.
        if not any(p["categoria"] not in ("Huevo", "Pollo") for p in datos["productos"]):
            continue
        sem = datos["semanas"][-1] if datos["semanas"] else ""
        if sem < corte_central:
            print(f"  {m['ciudad']} ({m['id']}): sin datos desde {sem or 'nunca'}, fuera del índice")
            continue
        con_datos.append({**m, "ultimaSemana": sem, "ultimaFecha": datos.get("ultimaFecha", ""),
                          "productos": len(datos["productos"])})
        ultima_semana = max(ultima_semana, sem)
        for p in datos["productos"]:
            productos.setdefault(p["id"], {k: p[k] for k in ("id", "nombre", "calidad", "categoria")})
            u = p["semanas"][-1]
            if u["semana"] >= hoy_iso:
                ultimos[p["id"]][m["id"]] = u["frec"]
                if u.get("u") == "pz":
                    unidades[p["id"]][m["id"]] = "pz"
    indice = {
        "version": VERSION,
        "generado": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "fuente": "SNIIM - Secretaría de Economía. Precios de mayoreo, pesos por kg (calculado).",
        "unidad": "MXN/kg",
        "ultimaSemana": ultima_semana,
        "mercados": con_datos,
        "productos": sorted(productos.values(), key=lambda p: (p["nombre"], p["calidad"])),
        "ultimos": ultimos,
        "unidades": unidades,
        "dudosos": dudosos(ultimos, unidades),
    }
    escribir_json(INDICE, indice)
    return indice


def marcar_dudosos(indice: dict) -> None:
    """Pone "dudoso": true en los productos de cada central que el índice marcó (y lo quita a los demás),
    para que la app lo sepa con solo leer el archivo de la central."""
    for m in indice["mercados"]:
        archivo = DIR_MERCADOS / f"{m['id']}.json"
        datos = json.loads(archivo.read_text(encoding="utf-8"))
        cambio = False
        for p in datos["productos"]:
            nuevo = m["id"] in indice["dudosos"].get(p["id"], [])
            if nuevo != p.get("dudoso", False):
                cambio = True
                if nuevo:
                    p["dudoso"] = True
                else:
                    p.pop("dudoso", None)
        if cambio:
            escribir_json(archivo, datos)


def escribir_json(ruta: Path, datos: dict) -> None:
    ruta.write_text(json.dumps(datos, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")


# ---------------------------------------------------------------- main

def main() -> None:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--desde", type=date.fromisoformat, help="fecha inicial AAAA-MM-DD (se ajusta al lunes)")
    ap.add_argument("--hasta", type=date.fromisoformat, default=date.today(), help="fecha final AAAA-MM-DD")
    ap.add_argument("--mercados", nargs="*", help="ids de mercado (por defecto, todos)")
    ap.add_argument("--solo-indice", action="store_true", help="no descargar, solo regenerar indice.json")
    ap.add_argument("--fuentes", nargs="*", default=["frutas", "huevo", "pollo"], choices=["frutas", "huevo", "pollo"],
                    help="qué descargar (por defecto, todo)")
    args = ap.parse_args()

    mercados = json.loads(CATALOGO_MERCADOS.read_text(encoding="utf-8"))

    if not args.solo_indice:
        # Siempre desde un lunes, para que cada semana descargada quede completa.
        desde = lunes(args.desde or (args.hasta - timedelta(weeks=2)))
        sesion = requests.Session()
        sesion.headers["User-Agent"] = "Mozilla/5.0"
        elegidos = [m for m in mercados if not args.mercados or m["id"] in args.mercados]
        pollo = descargar_pollo(desde, args.hasta, sesion) if "pollo" in args.fuentes else {}
        if pollo:
            print("Pollo: " + ", ".join(f"{r} ({len(fs)} filas)" for r, fs in pollo.items()))
        fallidos: list[str] = []
        filas_frutas = 0
        for m in elegidos:
            filas: list[dict] = []
            inicio = desde
            try:
                while "frutas" in args.fuentes and inicio <= args.hasta:
                    fin = min(inicio + timedelta(days=TAMANO_BLOQUE_DIAS - 1), args.hasta)
                    filas += descargar(m["id"], inicio, fin, sesion)
                    inicio = fin + timedelta(days=1)
                    time.sleep(1)  # ser amables con el servidor
            except RuntimeError as e:
                # Antes un solo mercado caído tiraba la corrida entera y se perdía la semana de todos.
                print(f"  ERROR {m['ciudad']} ({m['id']}): {e}; se conservan sus datos anteriores", file=sys.stderr)
                fallidos.append(m["id"])
                continue
            filas_frutas += len(filas)
            if "huevo" in args.fuentes:
                filas += descargar_huevo(m["id"], desde, args.hasta, sesion)
            if pollo and (region := region_pollo(m)):
                filas += pollo.get(region, [])
            semanas, info, ultima_fecha = leer_mercado(m["id"])
            if filas:
                ultima_fecha = max(ultima_fecha, max(f["fecha"] for f in filas).isoformat())
            nuevas, info_nueva = agregar_semanas(filas)
            info.update(info_nueva)
            for pid, ps in nuevas.items():
                semanas[pid].update(ps)  # las semanas descargadas reemplazan a las guardadas
            if not semanas:
                print(f"{m['ciudad']} ({m['id']}): sin datos")
                continue
            salida = guardar_mercado(m["id"], semanas, info, ultima_fecha)
            print(f"{m['ciudad']} ({m['id']}): {len(filas)} filas -> "
                  f"{len(salida['productos'])} productos, {len(salida['semanas'])} semanas")

        if "frutas" in args.fuentes and elegidos and filas_frutas == 0:
            # Ninguna fila en ninguna central: casi seguro el SNIIM cambió su página. No publicar.
            sys.exit("ERROR: el SNIIM no devolvió ningún precio de frutas y hortalizas (¿cambió la página?)")
        if len(fallidos) > max(3, len(elegidos) // 10):
            sys.exit(f"ERROR: fallaron {len(fallidos)} de {len(elegidos)} centrales: {', '.join(fallidos)}")

    quitados = depurar_atipicos(mercados)
    print(f"Atípicos quitados: {quitados}")
    indice = generar_indice(mercados)
    marcar_dudosos(indice)
    print(f"Dudosos: {sum(len(v) for v in indice['dudosos'].values())}; "
          f"por pieza: {sum(len(v) for v in indice['unidades'].values())}")
    print(f"Índice: {len(indice['mercados'])} mercados, {len(indice['productos'])} productos, "
          f"última semana {indice['ultimaSemana']}, {INDICE.stat().st_size / 1024:.0f} KB")


if __name__ == "__main__":
    main()
