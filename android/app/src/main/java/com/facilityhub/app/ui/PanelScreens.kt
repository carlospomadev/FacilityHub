package com.facilityhub.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.facilityhub.app.data.ResumenGestionDto
import com.facilityhub.app.data.TrabajoGestionDto
import com.facilityhub.app.ui.theme.FhEspacio
import com.facilityhub.app.ui.theme.FhIcons
import com.facilityhub.app.ui.theme.FhTema

// FH-006 / P6-D3-3: panel de Explotacion (ADMIN y EXPLOTACION). Contadores y listados calculados por el backend
// (resumen y trabajos de gestion); Android no recalcula estados, vencimientos ni cifras. Solo lectura: las acciones
// siguen en las pantallas de destino (accionesPermitidas del backend).
// FH-009 / R4: indicadores con icono y tono semantico (la seleccion se marca tambien sin color: borde, icono de
// verificacion y estado accesible), accesos «Declarados» y «Solicitudes» separados de los filtros, TrabajoCard, deslizar
// para actualizar y fecha de los datos legible dentro del contenido (sin truncarse en la barra superior).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelGestionScreen(
    panel: PanelViewModel,
    onMantenimiento: (TrabajoGestionDto) -> Unit,
    onIntervencion: (Long) -> Unit,
    onDeclaraciones: () -> Unit,
    onSolicitudes: () -> Unit,
    onSesionCaducada: () -> Unit,
    onBack: () -> Unit
) {
    // Se recarga al abrir el panel y cada vez que se vuelve a el (el filtro elegido se conserva en el ViewModel y la
    // lista visible no se borra mientras llegan los datos nuevos).
    LaunchedEffect(Unit) { panel.cargar() }
    LaunchedEffect(panel.sesionCaducada) { if (panel.sesionCaducada) onSesionCaducada() }
    val r = panel.resumen
    val abreIntervencion = panel.filtro == FiltroPanel.PENDIENTE_VALIDACION || panel.filtro == FiltroPanel.REQUIERE_CORRECCION
    val lista = rememberLazyListState()

    ScreenScaffold(title = "Panel de Explotación", subtitle = "Qué requiere atención hoy", onAction = onBack) {
        PullToRefreshBox(
            isRefreshing = panel.refrescando,
            onRefresh = { panel.refrescar() },
            modifier = Modifier.fillMaxSize()
        ) {
            // Un unico contenido desplazable: con fuente grande los indicadores no dejan sin espacio a la lista.
            LazyColumn(
                state = lista,
                verticalArrangement = Arrangement.spacedBy(FhEspacio.s),
                contentPadding = PaddingValues(bottom = FhEspacio.l),
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "fecha") {
                    // La fecha la calcula el backend (Europe/Madrid); aqui solo se presenta legible.
                    Text(
                        r?.let { "Datos a ${fechaCorta(it.fecha)} · preaviso de ${it.preavisoDias} días" } ?: "Explotación",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                item(key = "indicadores") {
                    Indicadores(r, panel.filtro, enabled = !panel.loading, onFiltro = panel::seleccionar)
                }
                item(key = "cabecera") {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = FhEspacio.xs)) {
                            Text(
                                panel.filtro.etiqueta + if (panel.cargado) " (${panel.trabajos.size})" else "",
                                style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { panel.refrescar() }, enabled = !panel.loading) { Text("Actualizar") }
                        }
                        Text(ayudaFiltro(panel.filtro, r?.preavisoDias), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        // Carga inicial o cambio de filtro (sin datos que mostrar); una recarga usa el indicador de deslizar.
                        EstadoCargando(panel.loading && !panel.refrescando)
                        panel.error?.let { msg -> EstadoError(msg, enabled = !panel.loading) { panel.refrescar() } }
                        if (panel.cargado && !panel.loading && panel.error == null && panel.trabajos.isEmpty()) {
                            EstadoVacio("No hay trabajos en «${panel.filtro.etiqueta}».", FhIcons.Hecho)
                        }
                    }
                }
                items(panel.trabajos, key = { "${it.mantenimientoId}-${it.intervencionId}" }) { t ->
                    // Las bandejas de validacion abren la intervencion; el resto, la gestion del mantenimiento.
                    // El destino vuelve a validar el acceso contra el backend.
                    val id = t.intervencionId
                    val intervencion = id != null && abreIntervencion
                    TrabajoCard(t, preavisoDias = r?.preavisoDias, accion = if (intervencion) "Abrir intervención" else "Abrir mantenimiento") {
                        if (intervencion) onIntervencion(id!!) else onMantenimiento(t)
                    }
                }
                // FH-017-UI: las otras bandejas van despues de la lista, para que el primer trabajo se vea al abrir el
                // panel (tambien estan en «Centros» > Gestión).
                item(key = "accesos") {
                    Column(verticalArrangement = Arrangement.spacedBy(FhEspacio.s)) {
                        SeccionConAyuda("Otras bandejas", "Avisos de los inquilinos que Explotación debe atender")
                        AccesoBandeja("Declarados", "Empresas que los inquilinos dicen tener contratadas", r?.declaracionesPendientes,
                            FhIcons.Bandeja, onDeclaraciones)
                        AccesoBandeja("Solicitudes", "Peticiones para dar de alta una empresa nueva", r?.solicitudesPendientes,
                            FhIcons.Solicitud, onSolicitudes)
                    }
                }
            }
        }
    }
}

/** Frase que explica que contiene la lista elegida (lenguaje claro, FH-017-UI / P0-E). */
private fun ayudaFiltro(f: FiltroPanel, preaviso: Int?): String = when (f) {
    FiltroPanel.VENCIDOS -> "Revisiones cuya fecha límite ya ha pasado."
    FiltroPanel.PROXIMOS -> "Revisiones que vencen " + (preaviso?.let { "en los próximos $it días." } ?: "pronto.")
    FiltroPanel.PENDIENTE_VALIDACION -> "Trabajos enviados por el proveedor que Explotación debe comprobar."
    FiltroPanel.REQUIERE_CORRECCION -> "Trabajos devueltos al proveedor para que los corrija."
    FiltroPanel.SIN_ASIGNAR -> "Trabajos programados que aún no tienen empresa asignada."
}

@Composable
private fun Indicadores(
    r: ResumenGestionDto?,
    seleccionado: FiltroPanel,
    enabled: Boolean,
    onFiltro: (FiltroPanel) -> Unit
) {
    val valor: (Int?) -> String = { it?.toString() ?: "–" }
    // Las etiquetas cortas («Vencidos», «Próximos», «Pend. validación»...) las usa la prueba automatica; la explicacion
    // va debajo. Las cifras son las del backend: no se calcula ninguna aqui.
    // FH-017-UI / A.1: sin titulos de grupo (ganan altura para la primera tarjeta); el orden de las filas mantiene la
    // agrupacion: plazos, trabajos enviados por proveedores y asignacion.
    val filas = listOf(
        listOf(
            Indicador("Vencidos", "Plazo superado", valor(r?.vencidos), FiltroPanel.VENCIDOS, FhIcons.Vencido, Tono.ERROR),
            Indicador("Próximos", r?.let { "En ${it.preavisoDias} días" } ?: "Vencen pronto",
                valor(r?.proximos), FiltroPanel.PROXIMOS, FhIcons.Calendario, Tono.AVISO)),
        listOf(
            Indicador("Pend. validación", "Por comprobar", valor(r?.pendientesValidacion), FiltroPanel.PENDIENTE_VALIDACION, FhIcons.Reloj, Tono.INFO),
            Indicador("Corrección", "Devueltos", valor(r?.requierenCorreccion), FiltroPanel.REQUIERE_CORRECCION, FhIcons.Editar, Tono.ERROR)),
        listOf(
            Indicador("Sin asignar", "Sin empresa de mantenimiento", valor(r?.sinAsignar), FiltroPanel.SIN_ASIGNAR, FhIcons.SinAsignar, Tono.NEUTRO))
    )
    // Con fuente grande (>= 130 %) cada indicador ocupa una fila entera: a media anchura se partian las palabras.
    val grande = LocalDensity.current.fontScale >= 1.3f
    val filasVisibles = if (grande) filas.flatten().map { listOf(it) } else filas
    Column(verticalArrangement = Arrangement.spacedBy(FhEspacio.s)) {
        filasVisibles.forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(FhEspacio.s), modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                fila.forEach { ind ->
                    TarjetaIndicador(ind, activo = ind.filtro == seleccionado, enabled = enabled,
                        modifier = Modifier.weight(1f).fillMaxHeight()) { onFiltro(ind.filtro) }
                }
            }
        }
    }
}

@Composable
private fun TarjetaIndicador(ind: Indicador, activo: Boolean, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    // Inactivo: tarjeta blanca con la cifra en el color del estado. Activo: fondo del estado, borde grueso e icono de
    // verificacion (la seleccion no depende solo del color).
    val (fondoTono, contenidoTono) = coloresTono(ind.tono)
    val acento = when (ind.tono) {
        Tono.ERROR -> MaterialTheme.colorScheme.error
        Tono.AVISO -> FhTema.semanticos.aviso
        Tono.INFO -> FhTema.semanticos.info
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = if (activo) fondoTono else MaterialTheme.colorScheme.surfaceContainer,
        contentColor = if (activo) contenidoTono else MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.medium,
        border = if (activo) BorderStroke(2.dp, contenidoTono) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = if (activo) 0.dp else 1.dp,
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .semantics {
                selected = activo
                stateDescription = if (activo) "Filtro activo" else "Filtro no activo"
            }
            .clickable(enabled = enabled, role = Role.Tab, onClickLabel = "Filtrar por ${ind.titulo}", onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = FhEspacio.m, vertical = FhEspacio.xs + 2.dp)) {
            Icon(ind.icono, contentDescription = null, tint = if (activo) contenidoTono else acento, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(FhEspacio.s))
            Text(ind.valor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                color = if (activo) contenidoTono else acento)
            Spacer(Modifier.width(FhEspacio.s))
            Column(Modifier.weight(1f)) {
                Text(ind.titulo, style = MaterialTheme.typography.titleSmall)
                Text(ind.ayuda, style = MaterialTheme.typography.bodySmall,
                    color = if (activo) contenidoTono else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (activo) Icon(FhIcons.Hecho, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

private data class Indicador(
    val titulo: String,
    val ayuda: String,
    val valor: String,
    val filtro: FiltroPanel,
    val icono: ImageVector,
    val tono: Tono
)

/** Acceso a otra pantalla (no filtra la lista): fila con icono, nombre, contador del backend y flecha. */
@Composable
private fun AccesoBandeja(titulo: String, detalle: String, contador: Int?, icono: ImageVector, onClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClickLabel = "Abrir $titulo", onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.heightIn(min = 56.dp).padding(horizontal = FhEspacio.m, vertical = FhEspacio.s)) {
            Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(FhEspacio.m))
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleSmall)
                Text(detalle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (contador != null) {
                Text(
                    contador.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = FhEspacio.s)
                        .semantics { contentDescription = "$contador pendientes" }
                )
            }
            Icon(FhIcons.Siguiente, contentDescription = null)
        }
    }
}

/**
 * FH-009 / R4 y FH-017-UI: tarjeta de mantenimiento del panel. Jerarquia: ubicacion (zona comun o local) > que se
 * revisa (titulo en lenguaje claro y, debajo, periodicidad y termino tecnico) > plazo y estados > responsable, empresa
 * y fecha prevista. La franja lateral y el plazo marcan los vencidos y las correcciones (con texto, no solo color).
 * Sin empresa asignada se dice «Sin proveedor»: nunca se muestra una empresa de ejemplo.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TrabajoCard(t: TrabajoGestionDto, preavisoDias: Int?, accion: String, onClick: () -> Unit) {
    val vencido = t.diasHastaVencimiento < 0
    val correccion = t.estadoIntervencion == "REQUIERE_CORRECCION"
    val proximo = !vencido && preavisoDias != null && t.diasHastaVencimiento <= preavisoDias
    val tonoPlazo = when {
        vencido -> Tono.ERROR
        proximo -> Tono.AVISO
        else -> Tono.NEUTRO
    }
    val franja = when {
        vencido || correccion -> MaterialTheme.colorScheme.error
        t.estadoIntervencion == "PENDIENTE_VALIDACION" -> FhTema.semanticos.info
        proximo -> FhTema.semanticos.aviso
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val nombre = nombreClaroTipo(t.tipoMantenimiento)
    TarjetaFh(franja = franja, onClickLabel = accion, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EtiquetaUbicacion(
                zonaComun = t.zonaComun,
                texto = listOfNotNull(if (t.zonaComun) "Zona común" else t.local?.let { "Local $it" }, t.centro).joinToString(" · "),
                modifier = Modifier.weight(1f)
            )
            Icon(FhIcons.Siguiente, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(nombre.titulo, style = MaterialTheme.typography.titleMedium)
        // FH-017-UI / B: en la lista solo titulo claro y frecuencia; el nombre registrado de la API se ve en el detalle
        // del mantenimiento (subtitulo de «Intervenciones»), sin repetir la misma idea en la tarjeta.
        if (nombre.detalle != null) {
            Text(nombre.detalle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        // Plazo y estados en una fila que salta de linea si no caben (fuente al 200 %); el plazo va primero.
        FilaChips {
            EstadoChip(textoDias(t.diasHastaVencimiento), tonoPlazo, if (vencido) FhIcons.Vencido else FhIcons.Calendario)
            etiquetaEstado(t.estado)?.let { EstadoChip(it, tonoEstado(t.estado)) }
            t.estadoIntervencion?.let {
                EstadoChip(etiquetaValidacion(it), tonoValidacion(it), iconoValidacion(it))
            }
            if (t.proveedorAsignado == null) EstadoChip("Sin proveedor", Tono.AVISO, FhIcons.SinAsignar)
        }
        explicacionValidacion(t.estadoIntervencion)?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = FhEspacio.xs))
        responsableLegible(t.responsable)?.let { DatoTarjeta("Responsable", it) }
        t.proveedorAsignado?.let { DatoTarjeta("Empresa", it) }
        if (!t.fechaProgramada.isNullOrBlank()) DatoTarjeta("Fecha prevista", fechaCorta(t.fechaProgramada))
    }
}

/** Dato de una tarjeta: etiqueta en gris y valor destacado en la misma linea (salta de linea si no cabe). */
@Composable
internal fun DatoTarjeta(etiqueta: String, valor: String) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) { append("$etiqueta: ") }
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(valor) }
        },
        style = MaterialTheme.typography.bodySmall
    )
}

// Presentacion del valor calculado por el backend (no se recalcula).
internal fun textoDias(dias: Long) = when {
    dias < 0 -> "${-dias} ${if (dias == -1L) "día" else "días"} de retraso"
    dias == 0L -> "Vence hoy"
    else -> "Vence en $dias ${if (dias == 1L) "día" else "días"}"
}

internal fun etiquetaEstado(e: String?) = when (e) {
    "PROGRAMADO" -> "Programado"
    "PENDIENTE" -> "Pendiente"
    "EN_PROCESO" -> "En proceso"
    "FINALIZADO" -> "Finalizado (enviado)"
    "CANCELADO" -> "Cancelado"
    null -> null
    // FH-009 / R4: un estado nuevo del backend no se muestra como codigo interno (EN_ESPERA -> «En espera»).
    else -> e.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
}
