package ni.uni.nanobots.sentinel.ui.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ni.uni.nanobots.sentinel.R

/**
 * Paleta de Centinel: solo los colores del logo (diseno/diseno_app_sentinel.md).
 * - Negro y grises neutros: fondos.
 * - Azul #0A62E8: acciones, Centinelas y «todo bien» (vigilando, carga, llamar).
 * - Amarillo #F5C400: marca, vecinos de confianza y avisos (batería, vibración leve).
 * - Plateado (las caras claras del logo): receptores.
 * - Rojo: única excepción, solo para el intento de entrada.
 */
object Paleta {
    val Noche = Color(0xFF0A0A0C)
    val Sup = Color(0xFF141518)
    val Sup2 = Color(0xFF1D1F23)
    val Borde = Color(0xFF2C2F35)
    val Negro = Color(0xFF000000)
    val Nav = Color(0xFF0F1012)
    val AvisoFondo = Color(0xFF232529)
    val InterruptorApagado = Color(0xFF3A3D44)
    val Txt = Color(0xFFF4F5F7)
    val Txt2 = Color(0xFFA1A6AF)

    /** Azul del logo: botones e interruptores (texto blanco encima, 5,3:1). */
    val Azul = Color(0xFF0A62E8)

    /** Azul claro: íconos, textos y estados «todo bien» sobre negro (6,5:1). */
    val AzulC = Color(0xFF4A90FF)

    /** Amarillo del logo: marca, vecinos y avisos. Texto encima: Noche (12:1). */
    val Amarillo = Color(0xFFF5C400)

    /** Plateado de las caras del logo: receptores. */
    val Plata = Color(0xFFC7CDD6)

    /** Solo para intentos de entrada. */
    val Rojo = Color(0xFFFF5A5F)
    val RojoF = Color(0xFFD92D2D)
    val Gris = Color(0xFF7D828C)
}

/** Color de cada rol o estado, con su fondo suave. */
enum class Tono(val color: Color, val fondo: Color) {
    /** Centinelas y estados «todo bien». */
    AZUL(Paleta.AzulC, Paleta.AzulC.copy(alpha = 0.15f)),

    /** Marca, vecinos de confianza y avisos. */
    AMARILLO(Paleta.Amarillo, Paleta.Amarillo.copy(alpha = 0.14f)),

    /** Receptores. */
    PLATA(Paleta.Plata, Paleta.Plata.copy(alpha = 0.14f)),
    ROJO(Paleta.Rojo, Paleta.Rojo.copy(alpha = 0.14f)),
    GRIS(Paleta.Gris, Paleta.Gris.copy(alpha = 0.16f)),
}

object Fuentes {
    val Sora = FontFamily(
        Font(R.font.sora_semibold, FontWeight.SemiBold),
        Font(R.font.sora_bold, FontWeight.Bold),
        Font(R.font.sora_extrabold, FontWeight.ExtraBold),
    )
    val Inter = FontFamily(
        Font(R.font.inter_regular, FontWeight.Normal),
        Font(R.font.inter_medium, FontWeight.Medium),
        Font(R.font.inter_semibold, FontWeight.SemiBold),
        Font(R.font.inter_bold, FontWeight.Bold),
    )
    val Mono = FontFamily(
        Font(R.font.jetbrainsmono_medium, FontWeight.Medium),
        Font(R.font.jetbrainsmono_semibold, FontWeight.SemiBold),
    )
}

/** Estilos de texto usados en toda la app. */
object Tipo {
    val Titulo = TextStyle(fontFamily = Fuentes.Sora, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 26.sp, color = Paleta.Txt)
    val Cuerpo = TextStyle(fontFamily = Fuentes.Inter, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 21.sp, color = Paleta.Txt)
    val T1 = Cuerpo.copy(fontWeight = FontWeight.SemiBold)
    val T2 = Cuerpo.copy(fontSize = 12.5.sp, lineHeight = 17.sp, color = Paleta.Txt2)
    val Sub = Cuerpo.copy(fontSize = 13.5.sp, lineHeight = 19.sp, color = Paleta.Txt2)
    val Etiqueta = TextStyle(fontFamily = Fuentes.Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.99.sp, color = Paleta.Txt2)
    val Chip = TextStyle(fontFamily = Fuentes.Inter, fontWeight = FontWeight.Bold, fontSize = 10.5.sp, letterSpacing = 0.63.sp)
    val Boton = TextStyle(fontFamily = Fuentes.Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    val Mono = TextStyle(fontFamily = Fuentes.Mono, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = Paleta.Txt)
}

@Composable
fun SentinelTema(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Paleta.Azul,
            onPrimary = Color.White,
            background = Paleta.Noche,
            onBackground = Paleta.Txt,
            surface = Paleta.Sup,
            onSurface = Paleta.Txt,
            surfaceVariant = Paleta.Sup2,
            outline = Paleta.Borde,
            error = Paleta.Rojo,
        ),
        content = contenido,
    )
}
