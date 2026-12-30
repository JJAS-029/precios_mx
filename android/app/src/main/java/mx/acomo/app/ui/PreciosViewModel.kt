package mx.acomo.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.app.Activity
import mx.acomo.app.AvisosPrecios
import mx.acomo.app.BuildConfig
import mx.acomo.app.Compras
import mx.acomo.app.EstadoCompra
import mx.acomo.app.data.AlmacenLocal
import mx.acomo.app.data.ArticuloMandado
import mx.acomo.app.data.ListaGuardada
import mx.acomo.app.data.DatosGasolina
import mx.acomo.app.data.Estacion
import mx.acomo.app.data.DatosMercado
import mx.acomo.app.data.Indice
import mx.acomo.app.data.Mercado
import mx.acomo.app.data.Producto
import mx.acomo.app.data.RegistroPrecio
import mx.acomo.app.data.Temporada
import mx.acomo.app.data.Repositorio
import mx.acomo.app.data.evaluarPrecio
import mx.acomo.app.data.hoy
import mx.acomo.app.data.referenciasDeHoy
import mx.acomo.app.data.nombreVisible
import mx.acomo.app.ui.theme.EstiloColor
import mx.acomo.app.ui.theme.ModoTema

data class EstadoUi(
    val indice: Indice? = null,
    /** Historial del mercado elegido. */
    val datos: DatosMercado? = null,
    val cargando: Boolean = true,
    /** Mensaje si la descarga falló (se siguen mostrando los datos guardados si hay). */
    val error: String? = null,
    /** id del mercado elegido; null = el usuario aún no elige. */
    val mercado: String? = null,
    val registros: List<RegistroPrecio> = emptyList(),
    val ultimoLugar: String = "",
    val estilo: EstiloColor = EstiloColor.VERDE,
    val modo: ModoTema = ModoTema.SISTEMA,
    val plus: Boolean = false,
    /** Tutorial de bienvenida pendiente: solo en instalaciones nuevas (sin central elegida y sin haberlo visto). */
    val tutorialPendiente: Boolean = false,
    val mandado: List<ArticuloMandado> = emptyList(),
    val listas: List<ListaGuardada> = emptyList(),
    /** Productos con aviso de bajada: id -> nombre. */
    val seguidos: Map<String, String> = emptyMap(),
    /** Productos favoritos: id -> nombre. */
    val favoritos: Map<String, String> = emptyMap(),
    val avisos: Boolean = true,
    val avisosTemporada: Boolean = true,
    /** Índice de temporada por producto (varios años de historia). */
    val temporada: Temporada? = null,
    /** Precios de gasolina (se cargan al abrir la pantalla de gasolina). */
    val gasolina: DatosGasolina? = null,
    val cargandoGasolina: Boolean = false,
    /** Gasolineras favoritas: place_id -> nombre. */
    val gasolinerasFavoritas: Map<String, String> = emptyMap(),
    val errorGasolina: String? = null,
    /** Combustible que usa la persona (se recuerda entre visitas y lo usan los avisos). */
    val combustible: mx.acomo.app.data.Combustible = mx.acomo.app.data.Combustible.MAGNA,
    val avisosGasolina: Boolean = true,
) {
    val mercadoActual: Mercado? get() = indice?.mercados?.find { it.id == mercado }

    /** Datos que corresponden al mercado elegido (evita mostrar los del anterior mientras carga). */
    val datosActuales: DatosMercado? get() = datos?.takeIf { it.mercado == mercado }
}

class PreciosViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Repositorio.de(app)
    private val almacen = AlmacenLocal.de(app)

    private val _estado = MutableStateFlow(
        EstadoUi(
            mercado = almacen.mercado,
            ultimoLugar = almacen.ultimoLugar,
            estilo = EstiloColor.desde(almacen.estiloColor),
            modo = ModoTema.desde(almacen.modoTema),
            plus = almacen.plus,
            // Quien ya usa la app (tiene central) no lo ve al actualizar; lo puede abrir desde Ajustes.
            tutorialPendiente = almacen.mercado == null && !almacen.tutorialVisto,
            mandado = almacen.mandado,
            listas = almacen.listas,
            seguidos = almacen.seguidos,
            favoritos = almacen.favoritos,
            gasolinerasFavoritas = almacen.gasolinerasFavoritas,
            avisos = almacen.avisos,
            avisosTemporada = almacen.avisosTemporada,
            combustible = almacen.combustible,
            avisosGasolina = almacen.avisosGasolina,
        ),
    )
    val estado: StateFlow<EstadoUi> = _estado.asStateFlow()

    private var cargaMercado: Job? = null

    /** ¿A cómo? Plus con Google Play Billing. */
    private val compras = Compras(app) { activo ->
        // En la versión de desarrollo manda el interruptor de prueba, no Google Play.
        if (!activo && BuildConfig.DEBUG) return@Compras
        if (almacen.plus != activo) almacen.plus = activo
        _estado.update { it.copy(plus = activo) }
    }
    val compra: StateFlow<EstadoCompra> = compras.estado

    init {
        AvisosPrecios.programar(app)
        compras.conectar()
        viewModelScope.launch {
            val registros = almacen.registros()
            val indice = repo.indiceCache()
            val datos = _estado.value.mercado?.let { repo.mercadoCache(it) }
            val temporada = repo.temporadaCache()
            _estado.update { it.copy(indice = indice, datos = datos, registros = registros, temporada = temporada) }
            widget()
            actualizar()
        }
    }

    /** Descarga el índice y los datos del mercado elegido. */
    fun actualizar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            val error = runCatching {
                val indice = repo.descargarIndice()
                _estado.update { it.copy(indice = indice) }
                _estado.value.mercado?.let { id ->
                    val datos = repo.descargarMercado(id)
                    if (_estado.value.mercado == id) _estado.update { it.copy(datos = datos) }
                }
            }.exceptionOrNull()
            _estado.update { it.copy(cargando = false, error = error?.let { mensajeError() }) }
            widget()
            // Cambia una vez al año; si falla, se queda la copia guardada.
            runCatching { repo.descargarTemporada() }.onSuccess { tem -> _estado.update { it.copy(temporada = tem) } }
        }
    }

    fun cambiarGasolineraFavorita(estacion: Estacion) {
        val id = estacion.i.toString()
        val actuales = _estado.value.gasolinerasFavoritas
        val nuevas = if (id in actuales) actuales - id else actuales + (id to estacion.n)
        almacen.gasolinerasFavoritas = nuevas
        _estado.update { it.copy(gasolinerasFavoritas = nuevas) }
        // El precio de hoy queda como referencia: se avisa si baja desde aquí.
        val datos = _estado.value.gasolina
        almacen.referenciasGasolina = if (datos != null) {
            referenciasDeHoy(nuevas.keys, almacen.referenciasGasolina, datos, almacen.combustible, hoy())
        } else {
            almacen.referenciasGasolina.filterKeys { it in nuevas }
        }
        AvisosPrecios.programar(getApplication())
    }

    fun elegirCombustible(tipo: mx.acomo.app.data.Combustible) {
        if (tipo == almacen.combustible) return
        almacen.combustible = tipo
        _estado.update { it.copy(combustible = tipo) }
        // Otro combustible, otros precios: las referencias empiezan de nuevo con los de hoy.
        val datos = _estado.value.gasolina ?: return
        almacen.referenciasGasolina = referenciasDeHoy(
            almacen.gasolinerasFavoritas.keys, emptyMap(), datos, tipo, hoy(), reiniciar = true,
        )
    }

    fun cambiarAvisosGasolina(activo: Boolean) {
        almacen.avisosGasolina = activo
        _estado.update { it.copy(avisosGasolina = activo) }
        AvisosPrecios.programar(getApplication())
    }

    /** Copia guardada al instante; descarga otra si no hay o tiene más de 6 horas (los precios cambian a diario). */
    fun cargarGasolina(forzar: Boolean = false) {
        if (_estado.value.cargandoGasolina) return
        // Leer la copia (1 MB) tarda un momento: mientras, "cargando" y no "Sin precios de gasolina".
        val leerCopia = _estado.value.gasolina == null
        if (leerCopia) _estado.update { it.copy(cargandoGasolina = true) }
        viewModelScope.launch {
            if (leerCopia) {
                val copia = repo.gasolinaCache()
                _estado.update { it.copy(gasolina = copia ?: it.gasolina, cargandoGasolina = false) }
            }
            val horas = repo.horasDeCopia("gasolina.json")
            if (!forzar && _estado.value.gasolina != null && horas != null && horas < 6) return@launch
            _estado.update { it.copy(cargandoGasolina = true, errorGasolina = null) }
            val resultado = runCatching { repo.descargarGasolina() }
            _estado.update {
                it.copy(
                    gasolina = resultado.getOrNull() ?: it.gasolina,
                    cargandoGasolina = false,
                    errorGasolina = resultado.exceptionOrNull()?.let { _ ->
                        if (it.gasolina != null) "Sin conexión: mostrando los últimos precios guardados."
                        else "No se pudieron descargar los precios de gasolina. Revisa tu conexión."
                    },
                )
            }
        }
    }

    fun elegirMercado(id: String) {
        almacen.mercado = id
        _estado.update { it.copy(mercado = id, error = null) }
        cargaMercado?.cancel()
        cargaMercado = viewModelScope.launch {
            repo.mercadoCache(id)?.let { cache -> _estado.update { it.copy(datos = cache) } }
            _estado.update { it.copy(cargando = true) }
            val error = runCatching {
                val datos = repo.descargarMercado(id)
                if (_estado.value.mercado == id) _estado.update { it.copy(datos = datos) }
            }.exceptionOrNull()
            _estado.update { it.copy(cargando = false, error = error?.let { mensajeError() }) }
            widget()
        }
    }

    /** El widget de la pantalla de inicio muestra la central, favoritos y mandado: se redibuja al cambiar. */
    private fun widget() = mx.acomo.app.WidgetPrecios.actualizar(getApplication())

    private fun mensajeError(): String =
        if (_estado.value.datosActuales != null) {
            "Sin conexión: mostrando los últimos datos guardados."
        } else {
            "No se pudieron descargar los precios. Revisa tu conexión."
        }

    /** Devuelve el id del registro, para poder corregir su lugar o deshacerlo. */
    fun guardarPrecio(producto: Producto, precio: Double, mayoreo: Double, lugar: String): Long {
        val estado = _estado.value
        val registro = RegistroPrecio(
            id = System.currentTimeMillis(),
            fecha = hoy(),
            productoId = producto.id,
            producto = producto.nombreVisible,
            precio = precio,
            mayoreo = mayoreo,
            mercado = estado.mercado.orEmpty(),
            lugar = lugar.trim(),
            semaforo = evaluarPrecio(precio, mayoreo, producto.categoria).semaforo,
            unidad = producto.unidad,
        )
        almacen.ultimoLugar = lugar.trim()
        val nuevos = estado.registros + registro
        _estado.update { it.copy(registros = nuevos, ultimoLugar = lugar.trim()) }
        viewModelScope.launch { almacen.guardar(nuevos) }
        return registro.id
    }

    /** Corrige el "¿Dónde?" de un precio ya guardado. Falso si ya no existe (se borró en Mis precios). */
    fun cambiarLugar(id: Long, lugar: String): Boolean {
        val registros = _estado.value.registros
        if (registros.none { it.id == id }) return false
        val nuevos = registros.map { if (it.id == id) it.copy(lugar = lugar.trim()) else it }
        almacen.ultimoLugar = lugar.trim()
        _estado.update { it.copy(registros = nuevos, ultimoLugar = lugar.trim()) }
        viewModelScope.launch { almacen.guardar(nuevos) }
        return true
    }

    fun elegirEstilo(estilo: EstiloColor) {
        almacen.estiloColor = estilo.name
        _estado.update { it.copy(estilo = estilo) }
    }

    fun elegirModo(modo: ModoTema) {
        almacen.modoTema = modo.name
        _estado.update { it.copy(modo = modo) }
    }

    fun comprarPlus(actividad: Activity) = compras.comprar(actividad)

    /** Al abrir Ajustes: vuelve a consultar precio y compras (p. ej. un pago pendiente que ya se confirmó). */
    fun refrescarCompras() = compras.conectar()

    fun limpiarMensajeCompra() = compras.limpiarMensaje()

    override fun onCleared() = compras.cerrar()

    /** Solo en la versión de desarrollo: activar Plus sin comprar. */
    fun terminarTutorial() {
        almacen.tutorialVisto = true
        _estado.update { it.copy(tutorialPendiente = false) }
    }

    fun cambiarPlus(activo: Boolean) {
        almacen.plus = activo
        _estado.update { it.copy(plus = activo) }
    }

    // ----- mandado

    /** Agrega el producto (por pieza si se suele comprar así) o lo reemplaza; con kg <= 0 lo quita. */
    fun ponerEnMandado(producto: Producto, articulo: ArticuloMandado?) = cambiarMandado { lista ->
        val sin = lista.filterNot { it.productoId == producto.id }
        when {
            articulo == null || articulo.kg <= 0.0 -> sin
            sin.size == lista.size -> lista + articulo
            else -> lista.map { if (it.productoId == producto.id) articulo else it }
        }
    }

    /** Cambia la cantidad de un artículo ya en la lista; con kg <= 0 lo quita. */
    fun cambiarArticulo(articulo: ArticuloMandado) = cambiarMandado { lista ->
        if (articulo.kg <= 0.0) lista.filterNot { it.productoId == articulo.productoId }
        else lista.map { if (it.productoId == articulo.productoId) articulo else it }
    }

    // ----- listas guardadas

    /** Guarda la lista actual con ese nombre (si ya existe, la reemplaza). */
    fun guardarLista(nombre: String) {
        val limpio = nombre.trim().ifBlank { "Mi lista" }
        val nuevas = _estado.value.listas.filterNot { it.nombre.equals(limpio, ignoreCase = true) } +
            ListaGuardada(limpio, _estado.value.mandado)
        almacen.listas = nuevas
        _estado.update { it.copy(listas = nuevas) }
    }

    /** Reemplaza el mandado actual por la lista guardada. */
    fun cargarLista(lista: ListaGuardada) = cambiarMandado { lista.articulos }

    /** Deshacer al quitar un artículo: lo devuelve a su lugar (o al final). */
    fun restaurarArticulo(articulo: ArticuloMandado, posicion: Int) = cambiarMandado { lista ->
        if (lista.any { it.productoId == articulo.productoId }) lista
        else lista.toMutableList().apply { add(posicion.coerceIn(0, size), articulo) }
    }

    fun borrarLista(nombre: String) {
        val nuevas = _estado.value.listas.filterNot { it.nombre == nombre }
        almacen.listas = nuevas
        _estado.update { it.copy(listas = nuevas) }
    }

    fun vaciarMandado() = cambiarMandado { emptyList() }

    private fun cambiarMandado(cambio: (List<ArticuloMandado>) -> List<ArticuloMandado>) {
        val nueva = cambio(_estado.value.mandado)
        almacen.mandado = nueva
        _estado.update { it.copy(mandado = nueva) }
        widget()
    }

    // ----- favoritos

    fun cambiarFavorito(producto: Producto) {
        val actuales = _estado.value.favoritos
        val nuevos = if (producto.id in actuales) actuales - producto.id else actuales + (producto.id to producto.nombreVisible)
        almacen.favoritos = nuevos
        _estado.update { it.copy(favoritos = nuevos) }
        widget()
    }

    // ----- avisos de precios bajos

    fun seguir(producto: Producto, activo: Boolean) {
        val nuevos = if (activo) _estado.value.seguidos + (producto.id to producto.nombreVisible)
        else _estado.value.seguidos - producto.id
        // Al seguir el primer producto, la semana actual ya la está viendo: avisar desde la siguiente.
        if (activo && almacen.semanaAvisada.isBlank()) {
            _estado.value.datosActuales?.semanas?.lastOrNull()?.let { almacen.semanaAvisada = it }
        }
        almacen.seguidos = nuevos
        if (activo && !almacen.avisos) almacen.avisos = true
        _estado.update { it.copy(seguidos = nuevos, avisos = almacen.avisos) }
        AvisosPrecios.programar(getApplication())
        widget()
    }

    /** Deshacer de "Quitar" en Ajustes. */
    fun volverASeguir(productoId: String, nombre: String) {
        val nuevos = _estado.value.seguidos + (productoId to nombre)
        almacen.seguidos = nuevos
        _estado.update { it.copy(seguidos = nuevos) }
        AvisosPrecios.programar(getApplication())
    }

    fun dejarDeSeguir(productoId: String) {
        val nuevos = _estado.value.seguidos - productoId
        almacen.seguidos = nuevos
        _estado.update { it.copy(seguidos = nuevos) }
        AvisosPrecios.programar(getApplication())
    }

    fun cambiarAvisosTemporada(activo: Boolean) {
        almacen.avisosTemporada = activo
        _estado.update { it.copy(avisosTemporada = activo) }
        AvisosPrecios.programar(getApplication())
    }

    /** Después de conceder el permiso de notificaciones: el aviso de temporada ya puede programarse. */
    fun permisoNotificacionesCambio() = AvisosPrecios.programar(getApplication())

    fun cambiarAvisos(activo: Boolean) {
        almacen.avisos = activo
        _estado.update { it.copy(avisos = activo) }
        AvisosPrecios.programar(getApplication())
    }

    fun borrarRegistro(id: Long) {
        val nuevos = _estado.value.registros.filterNot { it.id == id }
        _estado.update { it.copy(registros = nuevos) }
        viewModelScope.launch { almacen.guardar(nuevos) }
    }
}
