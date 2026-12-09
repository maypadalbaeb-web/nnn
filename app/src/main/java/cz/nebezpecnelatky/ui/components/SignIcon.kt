package cz.nebezpecnelatky.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Vektorové (schematické) vykreslení značek přímo v Compose – bez bitmap, funguje offline.
 *
 * UPOZORNĚNÍ: symboly jsou zjednodušené kresby. Barvy, tvary kosočtverců a rozložení odpovídají
 * předpisům (GHS/CLP, ADR), jemné detaily symbolů (např. lebka, postava, ryba se stromem) se od
 * oficiálních piktogramů UNECE liší. Pro finální vydání je vhodné nahradit je oficiálními SVG.
 */
@Composable
fun SignIcon(code: String, size: Dp, modifier: Modifier = Modifier) {
    when (code) {
        "ORANGE" -> OrangePlate(modifier.size(width = size, height = size * 0.62f))
        "HOT" -> Canvas(modifier.size(size)) { drawHotTriangle() }
        "ARROWS" -> Canvas(modifier.size(size)) { drawArrows() }
        "NFPA" -> Canvas(modifier.size(size)) { drawNfpa() }
        else -> Canvas(modifier.size(size)) { drawDiamondSign(code) }
    }
}

private val Red = Color(0xFFD7141A)
private val Black = Color(0xFF111111)
private val White = Color.White
private val Yellow = Color(0xFFFFD500)
private val Orange = Color(0xFFFF6600)
private val Green = Color(0xFF00963F)
private val Blue = Color(0xFF0072BC)

private data class Spec(
    val top: Color,
    val bottom: Color,
    val symbol: String,
    val symbolColor: Color,
    val number: String? = null,
    val numberColor: Color = Black,
    val ghs: Boolean = false,
    val stripes: Boolean = false
)

private fun specFor(code: String): Spec = when (code) {
    "GHS01" -> Spec(White, White, "BOMB", Black, ghs = true)
    "GHS02" -> Spec(White, White, "FLAME", Black, ghs = true)
    "GHS03" -> Spec(White, White, "FLAMECIRCLE", Black, ghs = true)
    "GHS04" -> Spec(White, White, "CYLINDER", Black, ghs = true)
    "GHS05" -> Spec(White, White, "CORROSION", Black, ghs = true)
    "GHS06" -> Spec(White, White, "SKULL", Black, ghs = true)
    "GHS07" -> Spec(White, White, "EXCL", Black, ghs = true)
    "GHS08" -> Spec(White, White, "HEALTH", Black, ghs = true)
    "GHS09" -> Spec(White, White, "ENV", Black, ghs = true)
    "ADR-1" -> Spec(Orange, Orange, "BOMB", Black, "1")
    "ADR-1.4" -> Spec(Orange, Orange, "NONE", Black, "1.4", numberColor = Black)
    "ADR-1.5" -> Spec(Orange, Orange, "NONE", Black, "1.5")
    "ADR-1.6" -> Spec(Orange, Orange, "NONE", Black, "1.6")
    "ADR-2.1" -> Spec(Red, Red, "FLAME", White, "2", numberColor = White)
    "ADR-2.2" -> Spec(Green, Green, "CYLINDER", White, "2", numberColor = White)
    "ADR-2.3" -> Spec(White, White, "SKULL", Black, "2")
    "ADR-3" -> Spec(Red, Red, "FLAME", Black, "3", numberColor = White)
    "ADR-4.1" -> Spec(White, White, "FLAME", Black, "4", stripes = true)
    "ADR-4.2" -> Spec(White, Red, "FLAME", Black, "4")
    "ADR-4.3" -> Spec(Blue, Blue, "FLAME", Black, "4", numberColor = Black)
    "ADR-5.1" -> Spec(Yellow, Yellow, "FLAMECIRCLE", Black, "5.1")
    "ADR-5.2" -> Spec(Red, Yellow, "FLAME", Black, "5.2")
    "ADR-6.1" -> Spec(White, White, "SKULL", Black, "6")
    "ADR-6.2" -> Spec(White, White, "BIOHAZARD", Black, "6")
    "ADR-7A" -> Spec(White, White, "RADIATION", Black, "7")
    "ADR-7B" -> Spec(Yellow, White, "RADIATION", Black, "7")
    "ADR-7C" -> Spec(Yellow, White, "RADIATION", Black, "7")
    "ADR-8" -> Spec(White, Black, "CORROSION", Black, "8", numberColor = White)
    "ADR-9" -> Spec(White, White, "NONE", Black, "9", stripes = true)
    "ENV" -> Spec(White, White, "ENV", Black, ghs = false)
    "LQ" -> Spec(White, White, "LQ", Black)
    else -> Spec(Color.LightGray, Color.LightGray, "NONE", Black)
}

private fun DrawScope.diamond(inset: Float): Path {
    val s = size.minDimension
    return Path().apply {
        moveTo(s / 2, inset)
        lineTo(s - inset, s / 2)
        lineTo(s / 2, s - inset)
        lineTo(inset, s / 2)
        close()
    }
}

private fun DrawScope.drawDiamondSign(code: String) {
    val spec = specFor(code)
    val s = size.minDimension

    if (spec.ghs) {
        // GHS: červený rámeček, bílé pole.
        drawPath(diamond(s * 0.02f), Red)
        drawPath(diamond(s * 0.12f), White)
    } else {
        val outer = diamond(s * 0.01f)
        clipPath(outer) {
            drawRect(spec.top, Offset.Zero, Size(s, s / 2))
            drawRect(spec.bottom, Offset(0f, s / 2), Size(s, s / 2))
            if (spec.stripes) {
                // 4.1: červené svislé pruhy; 9: sedm černých svislých pruhů v horní polovině.
                val n = if (code == "ADR-9") 7 else 6
                val color = if (code == "ADR-9") Black else Red
                val w = s / (n * 2f)
                val h = if (code == "ADR-9") s / 2 else s
                for (i in 0 until n) {
                    drawRect(color, Offset(i * 2 * w + w / 2, 0f), Size(w, h))
                }
            }
        }
        // Tenká černá linka po obvodu (ADR).
        drawPath(diamond(s * 0.06f), Black, style = Stroke(width = s * 0.015f))
    }

    // Symbol
    if (spec.symbol == "LQ") {
        clipPath(diamond(s * 0.07f)) {
            drawRect(Black, Offset.Zero, Size(s, s * 0.36f))
            drawRect(Black, Offset(0f, s * 0.64f), Size(s, s * 0.36f))
        }
        return
    }

    val box = s * 0.46f
    val left = (s - box) / 2
    val top = if (spec.ghs) s * 0.26f else s * 0.2f
    withTransform({
        translate(left, top)
        scale(box / 100f, box / 100f, pivot = Offset.Zero)
    }) {
        drawSymbol(spec.symbol, spec.symbolColor, if (spec.ghs) White else spec.top)
    }

    // Číslo třídy v dolním rohu ADR značky.
    if (spec.number != null) {
        // Text se vykresluje přes nativní canvas.
        drawIntoNative(spec.number, spec.numberColor, s)
    }
}

private fun DrawScope.drawIntoNative(text: String, color: Color, s: Float) {
    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            this.color = color.toArgb()
            textSize = s * 0.17f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        }
        drawText(text, s / 2, s * 0.86f, paint)
    }
}

private fun flamePath(): Path = Path().apply {
    moveTo(50f, 6f)
    cubicTo(60f, 26f, 80f, 38f, 74f, 64f)
    cubicTo(71f, 78f, 62f, 90f, 50f, 92f)
    cubicTo(38f, 90f, 29f, 78f, 26f, 64f)
    cubicTo(24f, 50f, 34f, 46f, 40f, 34f)
    cubicTo(42f, 44f, 46f, 46f, 49f, 44f)
    cubicTo(54f, 36f, 46f, 22f, 50f, 6f)
    close()
}

private fun starPath(cx: Float, cy: Float, r: Float): Path = Path().apply {
    for (i in 0 until 10) {
        val rad = if (i % 2 == 0) r else r * 0.45f
        val ang = -PI / 2 + i * PI / 5
        val x = cx + (rad * cos(ang)).toFloat()
        val y = cy + (rad * sin(ang)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun DrawScope.drawSymbol(symbol: String, color: Color, bg: Color) {
    when (symbol) {
        "FLAME" -> drawPath(flamePath(), color)
        "FLAMECIRCLE" -> {
            withTransform({ translate(25f, 0f); scale(0.5f, 0.5f, pivot = Offset.Zero) }) {
                drawPath(flamePath(), color)
            }
            drawCircle(color, radius = 20f, center = Offset(50f, 72f), style = Stroke(width = 8f))
        }
        "CYLINDER" -> {
            drawRoundRect(color, Offset(32f, 30f), Size(36f, 62f), CornerRadius(16f, 16f))
            drawRect(color, Offset(44f, 14f), Size(12f, 18f))
            drawRect(color, Offset(40f, 8f), Size(20f, 8f))
        }
        "BOMB" -> {
            // Zjednodušený výbuch: hvězdice.
            val p = Path()
            val n = 12
            for (i in 0 until n * 2) {
                val rad = if (i % 2 == 0) 46f else 24f
                val ang = i * PI / n
                val x = 50f + (rad * cos(ang)).toFloat()
                val y = 52f + (rad * sin(ang)).toFloat()
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close()
            drawPath(p, color)
        }
        "CORROSION" -> {
            drawLine(color, Offset(12f, 12f), Offset(36f, 36f), strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(color, Offset(44f, 8f), Offset(68f, 32f), strokeWidth = 10f, cap = StrokeCap.Round)
            drawCircle(color, 6f, Offset(40f, 52f))
            drawCircle(color, 6f, Offset(72f, 48f))
            drawRect(color, Offset(8f, 72f), Size(84f, 12f))
            drawRect(color, Offset(60f, 56f), Size(30f, 18f))
        }
        "SKULL" -> {
            drawCircle(color, 26f, Offset(50f, 36f))
            drawRoundRect(color, Offset(36f, 52f), Size(28f, 20f), CornerRadius(4f, 4f))
            drawCircle(bg, 6f, Offset(40f, 36f))
            drawCircle(bg, 6f, Offset(60f, 36f))
            drawLine(color, Offset(10f, 66f), Offset(90f, 96f), strokeWidth = 9f, cap = StrokeCap.Round)
            drawLine(color, Offset(90f, 66f), Offset(10f, 96f), strokeWidth = 9f, cap = StrokeCap.Round)
        }
        "EXCL" -> {
            drawRoundRect(color, Offset(40f, 6f), Size(20f, 58f), CornerRadius(8f, 8f))
            drawCircle(color, 11f, Offset(50f, 84f))
        }
        "HEALTH" -> {
            drawCircle(color, 11f, Offset(50f, 14f))
            drawRoundRect(color, Offset(20f, 30f), Size(60f, 66f), CornerRadius(24f, 24f))
            drawPath(starPath(50f, 62f, 15f), bg)
        }
        "ENV" -> {
            // Strom (vlevo) a ryba (vpravo) nad hladinou – schematicky.
            drawRect(color, Offset(20f, 52f), Size(7f, 32f))
            drawCircle(color, 18f, Offset(23f, 38f))
            drawCircle(color, 11f, Offset(9f, 50f))
            drawCircle(color, 11f, Offset(38f, 50f))
            drawOval(color, Offset(52f, 62f), Size(34f, 18f))
            val tail = Path().apply { moveTo(86f, 71f); lineTo(98f, 60f); lineTo(98f, 82f); close() }
            drawPath(tail, color)
            drawLine(color, Offset(0f, 92f), Offset(100f, 92f), strokeWidth = 5f)
        }
        "RADIATION" -> {
            val c = Offset(50f, 50f)
            for (start in listOf(240f, 0f, 120f)) {
                drawArc(color, start, 60f, true, Offset(c.x - 44f, c.y - 44f), Size(88f, 88f))
            }
            drawCircle(bg, 12f, c)
            drawCircle(color, 8f, c)
        }
        "BIOHAZARD" -> {
            drawCircle(color, 18f, Offset(50f, 28f), style = Stroke(10f))
            drawCircle(color, 18f, Offset(30f, 62f), style = Stroke(10f))
            drawCircle(color, 18f, Offset(70f, 62f), style = Stroke(10f))
            drawCircle(color, 8f, Offset(50f, 52f))
        }
        else -> Unit
    }
}

private fun DrawScope.drawHotTriangle() {
    val s = size.minDimension
    val tri = Path().apply {
        moveTo(s / 2, s * 0.06f); lineTo(s * 0.96f, s * 0.92f); lineTo(s * 0.04f, s * 0.92f); close()
    }
    drawPath(tri, Red)
    // Teploměr
    drawRoundRect(White, Offset(s * 0.46f, s * 0.34f), Size(s * 0.08f, s * 0.3f), CornerRadius(s * 0.04f))
    drawCircle(White, s * 0.08f, Offset(s / 2, s * 0.68f))
}

private fun DrawScope.drawArrows() {
    val s = size.minDimension
    drawRect(White)
    fun arrow(cx: Float) {
        val p = Path().apply {
            moveTo(cx, s * 0.1f)
            lineTo(cx + s * 0.18f, s * 0.42f); lineTo(cx + s * 0.07f, s * 0.42f)
            lineTo(cx + s * 0.07f, s * 0.9f); lineTo(cx - s * 0.07f, s * 0.9f)
            lineTo(cx - s * 0.07f, s * 0.42f); lineTo(cx - s * 0.18f, s * 0.42f)
            close()
        }
        drawPath(p, Black)
    }
    arrow(s * 0.3f)
    arrow(s * 0.7f)
}

private fun DrawScope.drawNfpa() {

private fun DrawScope.drawNfpa() {
    val s = size.minDimension
    val c = Offset(s / 2, s / 2)

    fun quad(a: Offset, b: Offset, c: Offset, d: Offset): Path = Path().apply {
        moveTo(a.x, a.y)
        lineTo(b.x, b.y)
        lineTo(c.x, c.y)
        lineTo(d.x, d.y)
        close()
    }

    val t = Offset(s / 2, 0f)
    val r = Offset(s, s / 2)
    val b = Offset(s / 2, s)
    val l = Offset(0f, s / 2)

    val tr = Offset(s * 0.75f, s * 0.25f)
    val br = Offset(s * 0.75f, s * 0.75f)
    val bl = Offset(s * 0.25f, s * 0.75f)
    val tl = Offset(s * 0.25f, s * 0.25f)

    drawPath(quad(t, tr, c, tl), Red)
    drawPath(quad(tr, r, br, c), Yellow)
    drawPath(quad(c, br, b, bl), White)
    drawPath(quad(tl, c, bl, l), Blue)
    drawPath(quad(t, r, b, l), Black, style = Stroke(width = s * 0.02f))
    drawPath(quad(tl, tr, br, bl), Black, style = Stroke(width = s * 0.01f))
}

@Composable
private fun OrangePlate(modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Orange)
            drawRect(Black, style = Stroke(width = size.height * 0.04f))
            drawLine(Black, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = size.height * 0.04f)
        }
        Box(Modifier.matchParentSize()) {
            BasicText(
                "33",
                modifier = Modifier.align(Alignment.TopCenter),
                style = TextStyle(color = Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            )
            BasicText(
                "1203",
                modifier = Modifier.align(Alignment.BottomCenter),
                style = TextStyle(color = Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            )
        }
    }
}
