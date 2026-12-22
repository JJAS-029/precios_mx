"""Revisa los datos antes de publicarlos (lo corre GitHub Actions antes del commit).

    python recolector/validar.py precios     # data/indice.json y data/mercados/*.json
    python recolector/validar.py gasolina    # data/gasolina.json
    python recolector/validar.py frescura    # que los precios del SNIIM no lleven días sin actualizarse

Sale con error (y el workflow no publica y abre un aviso) si algo no cuadra. Compara contra la versión
publicada (git HEAD) para detectar caídas bruscas, por ejemplo si la fuente respondió a medias.
"""

from __future__ import annotations

import json
import subprocess
import sys
from datetime import date, datetime, timezone
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
INDICE = RAIZ / "data" / "indice.json"
GASOLINA = RAIZ / "data" / "gasolina.json"
DIR_MERCADOS = RAIZ / "data" / "mercados"

MIN_MERCADOS = 35
MIN_ESTACIONES = 12_000
CAIDA_MAXIMA = 0.20          # se permite perder hasta 20 % contra lo publicado
DIAS_MAX_SNIIM = 10          # el SNIIM publica a diario; la corrida es semanal
HORAS_MAX_GASOLINA = 30


def publicado(ruta: Path) -> dict | None:
    """La versión de [ruta] en git HEAD (None si no existe)."""
    rel = ruta.relative_to(RAIZ).as_posix()
    r = subprocess.run(["git", "show", f"HEAD:{rel}"], cwd=RAIZ, capture_output=True)
    if r.returncode != 0:
        return None
    return json.loads(r.stdout.decode("utf-8"))


def ultima_fecha_sniim(indice: dict) -> date | None:
    fechas = [m.get("ultimaFecha", "") for m in indice.get("mercados", [])]
    fechas = [f for f in fechas if f]
    return date.fromisoformat(max(fechas)) if fechas else None


def validar_precios() -> list[str]:
    errores = []
    indice = json.loads(INDICE.read_text(encoding="utf-8"))
    n = len(indice["mercados"])
    if n < MIN_MERCADOS:
        errores.append(f"solo {n} centrales en el índice (mínimo {MIN_MERCADOS})")
    antes = publicado(INDICE)
    if antes and n < len(antes["mercados"]) * (1 - CAIDA_MAXIMA):
        errores.append(f"el índice bajó de {len(antes['mercados'])} a {n} centrales")
    ultima = ultima_fecha_sniim(indice)
    if ultima is None or (date.today() - ultima).days > DIAS_MAX_SNIIM:
        errores.append(f"el precio más reciente es del {ultima}: el SNIIM no está dando datos nuevos")
    for m in indice["mercados"]:
        archivo = DIR_MERCADOS / f"{m['id']}.json"
        try:
            datos = json.loads(archivo.read_text(encoding="utf-8"))
        except (OSError, ValueError) as e:
            errores.append(f"{archivo.name}: no se puede leer ({e})")
            continue
        for p in datos["productos"]:
            for s in p["semanas"]:
                if not (0 < s["frec"] < 2000):
                    errores.append(f"{archivo.name}: {p['id']} {s['semana']} con precio {s['frec']}")
    return errores


def validar_gasolina() -> list[str]:
    errores = []
    datos = json.loads(GASOLINA.read_text(encoding="utf-8"))
    n = len(datos["estaciones"])
    if n < MIN_ESTACIONES:
        errores.append(f"solo {n} gasolineras (mínimo {MIN_ESTACIONES})")
    antes = publicado(GASOLINA)
    if antes and n < len(antes["estaciones"]) * (1 - CAIDA_MAXIMA):
        errores.append(f"las gasolineras bajaron de {len(antes['estaciones'])} a {n}")
    generado = datetime.fromisoformat(datos["generado"])
    horas = (datetime.now(timezone.utc) - generado).total_seconds() / 3600
    if horas > HORAS_MAX_GASOLINA:
        errores.append(f"gasolina.json se generó hace {horas:.0f} horas")
    return errores


def validar_frescura() -> list[str]:
    """Para la corrida diaria de gasolina: avisa si la semanal del SNIIM dejó de correr o de traer datos."""
    ultima = ultima_fecha_sniim(json.loads(INDICE.read_text(encoding="utf-8")))
    if ultima is None or (date.today() - ultima).days > DIAS_MAX_SNIIM:
        return [f"los precios del SNIIM publicados son del {ultima}: revisar el workflow 'Actualizar precios SNIIM'"]
    return []


def main() -> None:
    modo = sys.argv[1] if len(sys.argv) > 1 else ""
    revisar = {"precios": validar_precios, "gasolina": validar_gasolina, "frescura": validar_frescura}.get(modo)
    if revisar is None:
        sys.exit(__doc__)
    errores = revisar()
    if errores:
        print("Datos NO válidos:", *[f"  - {e}" for e in errores[:30]], sep="\n")
        sys.exit(1)
    print(f"Datos de {modo}: bien")


if __name__ == "__main__":
    main()
