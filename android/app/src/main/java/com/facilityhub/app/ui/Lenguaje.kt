package com.facilityhub.app.ui

import java.text.Normalizer
import java.util.Locale

// FH-017-UI / P0-E: lenguaje claro para quien no conoce el mantenimiento de centros comerciales. Solo presentacion:
// el valor que devuelve la API no se modifica, no se envia distinto al backend y se sigue mostrando como dato
// secundario o en el detalle. Los nombres reconocidos son EXACTAMENTE los de los tipos de la demo (V2 y la zona comun
// sembrada por scripts/demo); cualquier otro nombre se muestra tal cual, sin deducir periodicidad ni instalacion.

/** Titulo comprensible y detalle secundario (periodicidad y termino tecnico) de un tipo de mantenimiento. */
internal data class NombreClaro(val titulo: String, val detalle: String?)

private fun clave(texto: String): String =
    Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .lowercase(Locale.ROOT)
        .replace(Regex("\\s+"), " ")

// Nombre del tipo en la API (sin tildes ni mayusculas) -> presentacion. La periodicidad solo se indica cuando el propio
// nombre la declara (trimestral, semestral, anual); para el grupo de presion no se afirma su funcion ni su frecuencia.
private val TIPOS_CONOCIDOS = mapOf(
    "revision pci trimestral" to NombreClaro("Revisión de protección contra incendios", "Cada 3 meses · PCI"),
    "mantenimiento de climatizacion semestral" to NombreClaro("Revisión del sistema de climatización", "Cada 6 meses · Climatización"),
    "revision electrica anual" to NombreClaro("Revisión de la instalación eléctrica", "Cada año · Baja tensión"),
    // La ubicacion (zona comun) ya la muestra la etiqueta de la tarjeta: sin detalle, para no repetirla (A.1).
    "revision grupo de presion (zona comun)" to NombreClaro("Revisión del grupo de presión", null)
)

/** Presentacion de un tipo de mantenimiento. Desconocido: el nombre original como titulo y sin detalle inventado. */
internal fun nombreClaroTipo(nombreApi: String?): NombreClaro {
    if (nombreApi.isNullOrBlank()) return NombreClaro("Mantenimiento", null)
    return TIPOS_CONOCIDOS[clave(nombreApi)] ?: NombreClaro(nombreApi, null)
}

/** Periodicidad legible a partir de los meses que devuelve la API (dato real, no deducido del nombre). */
internal fun periodicidadCorta(meses: Int?): String? = when (meses) {
    null, 0 -> null
    1 -> "Cada mes"
    12 -> "Cada año"
    24 -> "Cada 2 años"
    else -> "Cada $meses meses"
}

// ---------- FH-017-UI / P0-F: nombres de demostracion ----------
// Solo presentacion. El alias se aplica UNICAMENTE si el registro coincide exactamente con el sembrado de la demo
// (V2__cargar_datos_demo.sql y scripts/demo/demo-datos.ps1) en TODOS sus campos identificativos. El nombre original
// sigue visible en la tarjeta (trazabilidad y pruebas automaticas) y nunca se envia distinto a la API.

/** Alias de demostracion de un local (codigo + nombre registrados). */
internal fun aliasLocal(codigo: String?, nombre: String?): String? = when {
    codigo == "L-101" && nombre == "Restaurante Demo" -> "Restaurante La Plaza"
    codigo == "L-205" && nombre == "Tienda Demo" -> "Tienda Moda Sol"
    else -> null
}

/** Alias de demostracion de un inquilino (CIF + razon social + nombre comercial registrados). */
internal fun aliasInquilino(cif: String?, razonSocial: String?, nombreComercial: String?): String? = when {
    cif == "B00000001" && razonSocial == "Restauracion Demo SL" && nombreComercial == "Restaurante Demo" -> "Restaurante La Plaza"
    cif == "B00000002" && razonSocial == "Retail Demo SL" && nombreComercial == "Tienda Demo" -> "Moda Sol"
    else -> null
}

/**
 * Alias de demostracion de la empresa de mantenimiento (CIF + razon social). El CIF coincide con el del inquilino A en
 * el sembrado, por eso se exige tambien la razon social exacta.
 */
internal fun aliasProveedor(cif: String?, razonSocial: String?): String? =
    if (cif == "B00000001" && razonSocial == "Mantenimientos Demo S.L.") "Servicios Técnicos Centro" else null

/**
 * Responsable de la obligacion (quien la organiza y paga segun el contrato). NHOOD es la propiedad o gestion del centro;
 * no implica ningun contrato de servicio integral.
 */
internal fun responsableLegible(r: String?): String? = when (r) {
    "NHOOD" -> "Gestión del centro"
    "INQUILINO" -> "Inquilino"
    null, "" -> null
    else -> r.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
}

/**
 * Explicacion breve de un estado de validacion. La etiqueta corta (etiquetaValidacion) se conserva porque la usan la
 * prueba automatica y el resto de pantallas; esta frase la acompana donde hay espacio.
 */
internal fun explicacionValidacion(e: String?): String? = when (e) {
    "PENDIENTE_VALIDACION" -> "Explotación debe comprobar el trabajo presentado"
    "REQUIERE_CORRECCION" -> "Se han pedido cambios al proveedor"
    "APROBADO" -> "Revisión aprobada por Explotación"
    "CERRADO_SIN_CUMPLIMIENTO" -> "No cuenta como revisión aprobada"
    else -> null
}
