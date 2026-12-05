package com.facilityhub.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// FH-017-UI: paleta inspirada en la maqueta visual de referencia (azul oscuro de cabecera #0F2B3D, verde de accion
// #0B6656, fondo #F3F6F7 y tarjetas blancas). Sustituye a la paleta FH-009 (azul petroleo #0F5C6E). El color se sigue
// reservando para los estados: rojo vencido/correccion, ambar proximo, azul pendiente y verde aprobado.

internal val AzulCabecera = Color(0xFF0F2B3D)
internal val VerdeAccion = Color(0xFF0B6656)

internal val EsquemaClaro = lightColorScheme(
    primary = VerdeAccion,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F3EA),
    onPrimaryContainer = Color(0xFF0A4A3E),
    inversePrimary = Color(0xFF7FD6BF),
    secondary = Color(0xFF163447),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9E6EC),
    onSecondaryContainer = AzulCabecera,
    tertiary = Color(0xFF1D5FA8),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE6EFFA),
    onTertiaryContainer = Color(0xFF123F73),
    error = Color(0xFFB42318),
    onError = Color.White,
    errorContainer = Color(0xFFFDECEA),
    onErrorContainer = Color(0xFF7A1A12),
    background = Color(0xFFF3F6F7),
    onBackground = Color(0xFF13242D),
    surface = Color(0xFFF3F6F7),
    onSurface = Color(0xFF13242D),
    surfaceVariant = Color(0xFFE4EAEC),
    onSurfaceVariant = Color(0xFF4A5B63),
    surfaceTint = VerdeAccion,
    inverseSurface = Color(0xFF13242D),
    inverseOnSurface = Color(0xFFEAF1F4),
    outline = Color(0xFF5F6F77),
    outlineVariant = Color(0xFFDCE3E6),
    surfaceBright = Color(0xFFF3F6F7),
    surfaceDim = Color(0xFFD5DCDF),
    // Las tarjetas usan surfaceContainer: blancas sobre el fondo gris claro, como en la referencia.
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF9FBFB),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFEEF2F3),
    surfaceContainerHighest = Color(0xFFECEFF0)
)

internal val EsquemaOscuro = darkColorScheme(
    primary = Color(0xFF7FD6BF),
    onPrimary = Color(0xFF00382D),
    primaryContainer = Color(0xFF0B5144),
    onPrimaryContainer = Color(0xFFC8F2E4),
    inversePrimary = VerdeAccion,
    secondary = Color(0xFFB5CAD6),
    onSecondary = Color(0xFF1C3442),
    secondaryContainer = Color(0xFF2A4556),
    onSecondaryContainer = Color(0xFFD9E6EC),
    tertiary = Color(0xFFA9C8F0),
    onTertiary = Color(0xFF0F2F57),
    tertiaryContainer = Color(0xFF1B3350),
    onTertiaryContainer = Color(0xFFDCE8F8),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    background = Color(0xFF0E1A21),
    onBackground = Color(0xFFE2EAEE),
    surface = Color(0xFF0E1A21),
    onSurface = Color(0xFFE2EAEE),
    surfaceVariant = Color(0xFF33444D),
    onSurfaceVariant = Color(0xFFB4C3CA),
    surfaceTint = Color(0xFF7FD6BF),
    inverseSurface = Color(0xFFE2EAEE),
    inverseOnSurface = Color(0xFF1C2A31),
    outline = Color(0xFF8A9BA3),
    outlineVariant = Color(0xFF33444D),
    surfaceBright = Color(0xFF34444C),
    surfaceDim = Color(0xFF0E1A21),
    surfaceContainerLowest = Color(0xFF0A141A),
    surfaceContainerLow = Color(0xFF121F26),
    surfaceContainer = Color(0xFF16252D),
    surfaceContainerHigh = Color(0xFF1E2E37),
    surfaceContainerHighest = Color(0xFF283942)
)

/**
 * Colores semanticos de estado que Material 3 no define (exito, aviso, informativo e historico P5) y, desde FH-017-UI,
 * los de la cabecera y de la ubicacion (zona comun frente a local).
 */
@Immutable
data class ColoresSemanticos(
    val exito: Color, val exitoContenedor: Color, val onExitoContenedor: Color,
    val aviso: Color, val avisoContenedor: Color, val onAvisoContenedor: Color,
    val info: Color, val infoContenedor: Color, val onInfoContenedor: Color,
    val historico: Color, val historicoContenedor: Color, val onHistoricoContenedor: Color,
    val cabecera: Color, val onCabecera: Color, val onCabeceraSuave: Color,
    val zonaComun: Color, val zonaComunContenedor: Color,
    val local: Color, val localContenedor: Color
)

internal val SemanticosClaro = ColoresSemanticos(
    exito = Color(0xFF256F45), exitoContenedor = Color(0xFFE3F2E9), onExitoContenedor = Color(0xFF12452A),
    aviso = Color(0xFF8A5300), avisoContenedor = Color(0xFFFCF0DA), onAvisoContenedor = Color(0xFF5C3800),
    info = Color(0xFF1D5FA8), infoContenedor = Color(0xFFE6EFFA), onInfoContenedor = Color(0xFF123F73),
    historico = Color(0xFF6B5E52), historicoContenedor = Color(0xFFEDE6DE), onHistoricoContenedor = Color(0xFF2A211A),
    cabecera = AzulCabecera, onCabecera = Color.White, onCabeceraSuave = Color(0xFFB7CBD5),
    zonaComun = VerdeAccion, zonaComunContenedor = Color(0xFFE4F4EE),
    local = Color(0xFF1D5FA8), localContenedor = Color(0xFFE8F0FA)
)

internal val SemanticosOscuro = ColoresSemanticos(
    exito = Color(0xFF8FD9A6), exitoContenedor = Color(0xFF0F5128), onExitoContenedor = Color(0xFFCDEED6),
    aviso = Color(0xFFFFB951), avisoContenedor = Color(0xFF5C3A00), onAvisoContenedor = Color(0xFFFFE2B3),
    info = Color(0xFFA9C8F0), infoContenedor = Color(0xFF1B3350), onInfoContenedor = Color(0xFFDCE8F8),
    historico = Color(0xFFD6C3B0), historicoContenedor = Color(0xFF4B4036), onHistoricoContenedor = Color(0xFFEDE6DE),
    cabecera = Color(0xFF0A1C28), onCabecera = Color(0xFFEAF1F4), onCabeceraSuave = Color(0xFF9DB6C2),
    zonaComun = Color(0xFF7FD6BF), zonaComunContenedor = Color(0xFF12372F),
    local = Color(0xFFA9C8F0), localContenedor = Color(0xFF1B3350)
)
