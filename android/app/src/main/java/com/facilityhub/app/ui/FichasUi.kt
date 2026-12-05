package com.facilityhub.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.facilityhub.app.data.InstalacionDto
import com.facilityhub.app.data.LocalDto
import com.facilityhub.app.ui.theme.FhEspacio
import com.facilityhub.app.ui.theme.FhIcons
import com.facilityhub.app.ui.theme.FhTema
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

// FH-017-UI / Etapa B: piezas de presentacion del detalle del centro, del local y de las fichas de obligaciones.
// Solo presentacion: usan los datos que ya devuelve la API, no cambian llamadas, permisos ni navegacion.

/** Dias hasta una fecha AAAA-MM-DD (informativo; el estado de cumplimiento lo decide el backend). */
internal fun diasHastaFecha(fecha: String?): Long? = try {
    if (fecha.isNullOrBlank()) null else ChronoUnit.DAYS.between(LocalDate.now(ZoneId.of("Europe/Madrid")), LocalDate.parse(fecha))
} catch (_: Exception) { null }

/** Chip de plazo de una fecha de vencimiento (texto e icono, no solo color). */
@Composable
internal fun ChipPlazo(fecha: String?) {
    val dias = diasHastaFecha(fecha) ?: return
    EstadoChip(
        textoDias(dias),
        when { dias < 0 -> Tono.ERROR; dias <= 30 -> Tono.AVISO; else -> Tono.NEUTRO },
        if (dias < 0) FhIcons.Vencido else FhIcons.Calendario
    )
}

/** Icono en recuadro de color (cabecera de tarjetas de ubicacion). */
@Composable
internal fun IconoRecuadro(icono: ImageVector, zonaComun: Boolean) {
    val sem = FhTema.semanticos
    Surface(
        color = if (zonaComun) sem.zonaComunContenedor else sem.localContenedor,
        contentColor = if (zonaComun) sem.zonaComun else sem.local,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icono, contentDescription = null, modifier = Modifier.size(24.dp)) }
    }
}

/**
 * Nombre visible de un registro con alias de demostracion (P0/F): el alias como titulo y el nombre registrado debajo, en
 * su propio texto (trazabilidad; la prueba automatica lo busca exacto). Sin alias, solo el nombre registrado.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NombreConRegistro(alias: String?, registrado: String, estilo: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium) {
    if (alias == null) {
        Text(registrado, style = estilo)
    } else {
        Text(alias, style = estilo)
        // FlowRow: con fuente grande el nombre registrado baja de linea entero en vez de partirse letra a letra.
        FlowRow {
            Text("Nombre registrado: ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(registrado, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Tarjeta de acceso a las zonas comunes del centro (instalaciones y revisiones que no pertenecen a ningun local). */
@Composable
internal fun TarjetaZonasComunes(instalaciones: Int?, revisiones: Int?, onClick: () -> Unit) {
    TarjetaFh(franja = FhTema.semanticos.zonaComun, onClickLabel = "Abrir zonas comunes", onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoRecuadro(FhIcons.ZonaComun, zonaComun = true)
            Spacer(Modifier.width(FhEspacio.m))
            Column(Modifier.weight(1f)) {
                Text("Zonas comunes", style = MaterialTheme.typography.titleMedium)
                val resumen = listOfNotNull(
                    instalaciones?.let { "$it ${if (it == 1) "instalación" else "instalaciones"}" },
                    revisiones?.let { "$it ${if (it == 1) "obligación" else "obligaciones"}" }
                ).joinToString(" · ")
                Text(resumen.ifBlank { "Instalaciones y obligaciones del centro" }, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(FhIcons.Siguiente, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Tarjeta de un local del centro: alias (si se verifica), nombre registrado, codigo, planta y ubicacion. */
@Composable
internal fun TarjetaLocalCentro(local: LocalDto, onClick: () -> Unit) {
    val registrado = local.nombre ?: local.codigo
    val alias = aliasLocal(local.codigo, local.nombre)
    TarjetaFh(franja = FhTema.semanticos.local, onClickLabel = "Abrir local ${local.codigo}", onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoRecuadro(FhIcons.Edificio, zonaComun = false)
            Spacer(Modifier.width(FhEspacio.m))
            Column(Modifier.weight(1f)) {
                NombreConRegistro(alias, registrado)
                // El codigo va al principio (la prueba automatica busca «L-101*» y «L-205*»).
                Text(listOfNotNull(local.codigo, local.planta, local.ubicacion).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium, color = FhTema.semanticos.local)
            }
            Icon(FhIcons.Siguiente, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Fila de instalacion (nombre, tipo y estado) dentro de una tarjeta. */
@Composable
internal fun FilaInstalacionFicha(nombre: String, tipo: String?, estado: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Icon(FhIcons.Herramienta, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(FhEspacio.s))
        Column(Modifier.weight(1f)) {
            Text(nombre, style = MaterialTheme.typography.bodyLarge)
            tipo?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        EstadoChip(etiquetaEstadoInstalacion(estado), if (estado == "ACTIVA") Tono.EXITO else Tono.NEUTRO)
    }
}

/** Instalaciones de un local agrupadas en una sola tarjeta. */
@Composable
internal fun TarjetaInstalaciones(instalaciones: List<InstalacionDto>) {
    TarjetaFh {
        instalaciones.forEachIndexed { i, ins ->
            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FilaInstalacionFicha(ins.nombre, ins.tipo, ins.estado)
        }
    }
}

/**
 * Ficha de una obligacion: que revision (titulo claro), donde, cuando vence, quien es responsable y cada cuanto. El
 * nombre registrado del tipo no se repite en la tarjeta: se conserva en la ficha de la obligacion (trazabilidad).
 */
@Composable
internal fun TarjetaObligacionFicha(
    tipoApi: String,
    zonaComun: Boolean,
    // null = la pantalla ya indica la ubicacion (ficha del local): no se repite en cada tarjeta.
    ubicacion: String?,
    instalacion: String?,
    periodicidadMeses: Int?,
    proximaFecha: String,
    responsable: String?,
    onClick: (() -> Unit)?,
    // Nombre registrado del tipo, solo donde la tarjeta no abre una ficha que ya lo muestre.
    tipoRegistrado: String? = null
) {
    val nombre = nombreClaroTipo(tipoApi)
    val sem = FhTema.semanticos
    TarjetaFh(franja = if (zonaComun) sem.zonaComun else sem.local, onClickLabel = onClick?.let { "Ver mantenimientos" }, onClick = onClick) {
        if (ubicacion != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EtiquetaUbicacion(zonaComun, ubicacion, modifier = Modifier.weight(1f))
                if (onClick != null) Icon(FhIcons.Siguiente, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(nombre.titulo, style = MaterialTheme.typography.titleMedium)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(nombre.titulo, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (onClick != null) Icon(FhIcons.Siguiente, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        val frecuencia = periodicidadCorta(periodicidadMeses)
        listOfNotNull(frecuencia, instalacion?.takeIf { it.isNotBlank() }?.let { "Instalación: $it" })
            .takeIf { it.isNotEmpty() }?.let {
                Text(it.joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        FilaChips { ChipPlazo(proximaFecha) }
        DatoTarjeta("Próximo vencimiento", fechaCorta(proximaFecha))
        responsableLegible(responsable)?.let { DatoTarjeta("Responsable", it) }
        tipoRegistrado?.let { DatoTarjeta("Tipo registrado", it) }
    }
}
