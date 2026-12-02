package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnimeWorkoutTemplate
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.Environment3DStyle
import com.example.ui.theme.TemplateVisualTheme
import com.example.ui.theme.templateVisualThemeFor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun hasDedicatedPosterArtwork(template: AnimeWorkoutTemplate): Boolean =
    template.posterRes != 0

/**
 * Renders a 100% unique visual cover for every one of the 20 Anime Franchise Worlds:
 * - Dedicated high-resolution generated/curated anime world artwork when `posterRes != 0`.
 * - Bespoke Anime World Signature Posters driven by each franchise's `TemplateVisualTheme`
 *   (multi-stop atmospheric world gradients, dynamic energy lines, and franchise-specific emblem art)
 *   for franchises rendered procedurally so ZERO templates repeat the same image or color feel.
 */
@Composable
fun TemplateCoverArtwork(
    template: AnimeWorkoutTemplate,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (hasDedicatedPosterArtwork(template)) {
        Image(
            painter = painterResource(id = template.posterRes),
            contentDescription = "${template.name} artwork",
            contentScale = contentScale,
            alignment = Alignment.TopCenter,
            modifier = modifier
        )
        return
    }

    val worldTheme = remember(template.id) { templateVisualThemeFor(template.id) }
    val worldNum = remember(template.lotCode, template.id) {
        template.lotCode.filter { it.isDigit() }.ifBlank { "01" }.padStart(2, '0')
    }

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(worldTheme.stageDarkBg, worldTheme.stageMidBg, worldTheme.stageDarkBg)
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawAnimeWorldBackdrop(worldTheme)
            drawAnimeWorldEmblem(worldTheme, compact)
        }

        if (!compact) {
            Text(
                text = worldNum,
                style = TextStyle(
                    fontFamily = AntonFontFamily,
                    fontSize = 68.sp,
                    lineHeight = 68.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-2).sp
                ),
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
    }
}

private fun DrawScope.drawAnimeWorldBackdrop(theme: TemplateVisualTheme) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val cx = w * 0.56f
    val cy = h * 0.44f
    val mainR = maxOf(w, h) * 0.72f

    // Primary world aura glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                theme.accent.copy(alpha = 0.34f),
                theme.stageGridColor.copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = mainR
        ),
        radius = mainR,
        center = Offset(cx, cy)
    )

    // Secondary counter-glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.tertiaryGlow.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(w * 0.16f, h * 0.82f),
            radius = maxOf(w, h) * 0.52f
        ),
        radius = maxOf(w, h) * 0.52f,
        center = Offset(w * 0.16f, h * 0.82f)
    )

    // Speed lines / atmospheric rays radiating from focal point
    val rayCount = 16
    val rayLen = maxOf(w, h) * 1.05f
    for (i in 0 until rayCount) {
        val angle = i * (2.0 * PI / rayCount)
        drawLine(
            color = if (i % 2 == 0) theme.stageGridColor.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f),
            start = Offset(cx, cy),
            end = Offset(cx + (cos(angle) * rayLen).toFloat(), cy + (sin(angle) * rayLen).toFloat()),
            strokeWidth = if (i % 4 == 0) 1.6.dp.toPx() else 0.8.dp.toPx()
        )
    }

    // Perspective horizon grid lines at bottom
    val horizonY = h * 0.68f
    for (row in 0..4) {
        val t = row / 4f
        val y = horizonY + (h - horizonY) * (t * t)
        drawLine(
            color = theme.stageGridColor.copy(alpha = 0.14f + t * 0.10f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.dp.toPx()
        )
    }

    // Crisp left accent edge bar
    drawRect(
        color = theme.accent,
        topLeft = Offset.Zero,
        size = Size(5.dp.toPx(), h)
    )
}

private fun DrawScope.drawAnimeWorldEmblem(theme: TemplateVisualTheme, compact: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.58f
    val cy = h * (if (compact) 0.50f else 0.44f)
    val unit = minOf(w, h) * (if (compact) 0.34f else 0.31f)
    val mainStroke = Stroke(
        width = (if (compact) 2.2f else 3.2f).dp.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    val thinStroke = Stroke(
        width = (if (compact) 1.3f else 1.8f).dp.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )

    // Outer arcane ring
    drawCircle(
        color = Color.White.copy(alpha = 0.07f),
        radius = unit * 1.20f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = theme.stageGridColor.copy(alpha = 0.55f),
        radius = unit * 1.18f,
        center = Offset(cx, cy),
        style = thinStroke
    )

    when (theme.environment3DStyle) {
        Environment3DStyle.CLOVER_GRIMOIRE_TOWER -> {
            // Black Clover: Five-Leaf Clover Grimoire & Anti-Magic Greatsword
            for (i in 0 until 5) {
                val angle = -PI / 2.0 + i * (2.0 * PI / 5.0)
                val lx = cx + (cos(angle) * unit * 0.44f).toFloat()
                val ly = cy + (sin(angle) * unit * 0.44f).toFloat()
                drawCircle(
                    color = if (i == 0) theme.accent else theme.accent.copy(alpha = 0.85f),
                    radius = unit * 0.27f,
                    center = Offset(lx, ly)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.75f),
                    radius = unit * 0.27f,
                    center = Offset(lx, ly),
                    style = thinStroke
                )
            }
            // Anti-magic blade slash through center
            drawLine(
                color = Color.White,
                start = Offset(cx - unit * 0.72f, cy + unit * 0.72f),
                end = Offset(cx + unit * 0.72f, cy - unit * 0.72f),
                strokeWidth = mainStroke.width * 1.35f,
                cap = StrokeCap.Round
            )
        }

        Environment3DStyle.MAGNOLIA_FLAME_GUILD -> {
            // Fairy Tail: Rising Fire Dragon Flame Crest
            val flameOuter = Path().apply {
                moveTo(cx, cy - unit * 0.92f)
                cubicTo(cx + unit * 0.72f, cy - unit * 0.25f, cx + unit * 0.64f, cy + unit * 0.65f, cx, cy + unit * 0.82f)
                cubicTo(cx - unit * 0.64f, cy + unit * 0.65f, cx - unit * 0.72f, cy - unit * 0.25f, cx, cy - unit * 0.92f)
                close()
            }
            drawPath(flameOuter, theme.accent.copy(alpha = 0.35f))
            drawPath(flameOuter, theme.stageGridColor, style = mainStroke)
            val flameInner = Path().apply {
                moveTo(cx, cy - unit * 0.42f)
                cubicTo(cx + unit * 0.36f, cy + unit * 0.05f, cx + unit * 0.32f, cy + unit * 0.48f, cx, cy + unit * 0.62f)
                cubicTo(cx - unit * 0.32f, cy + unit * 0.48f, cx - unit * 0.36f, cy + unit * 0.05f, cx, cy - unit * 0.42f)
                close()
            }
            drawPath(flameInner, theme.tertiaryGlow, style = mainStroke)
        }

        Environment3DStyle.MIDNIGHT_TACTICIAN_DESK -> {
            // Death Note: Tactical Justice Scales & Precision Quill
            drawLine(Color.White, Offset(cx, cy - unit * 0.76f), Offset(cx, cy + unit * 0.74f), mainStroke.width, StrokeCap.Round)
            drawLine(Color.White, Offset(cx - unit * 0.72f, cy - unit * 0.36f), Offset(cx + unit * 0.72f, cy - unit * 0.36f), mainStroke.width, StrokeCap.Round)
            drawLine(Color.White, Offset(cx - unit * 0.42f, cy + unit * 0.74f), Offset(cx + unit * 0.42f, cy + unit * 0.74f), mainStroke.width, StrokeCap.Round)
            // Left and right balance pans
            listOf(-0.68f, 0.68f).forEach { side ->
                val px = cx + unit * side
                drawLine(theme.stageGridColor, Offset(px, cy - unit * 0.36f), Offset(px - unit * 0.22f, cy + unit * 0.16f), thinStroke.width)
                drawLine(theme.stageGridColor, Offset(px, cy - unit * 0.36f), Offset(px + unit * 0.22f, cy + unit * 0.16f), thinStroke.width)
                drawArc(
                    color = theme.tertiaryGlow,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(px - unit * 0.28f, cy + unit * 0.04f),
                    size = Size(unit * 0.56f, unit * 0.28f),
                    style = mainStroke
                )
            }
        }

        Environment3DStyle.INDUSTRIAL_CHAINSAW_YARD -> {
            // Chainsaw Man: Industrial Ripcord Starter Ring & Gear Teeth
            drawCircle(theme.accent, radius = unit * 0.54f, center = Offset(cx, cy), style = mainStroke)
            for (i in 0 until 10) {
                val a = i * (2.0 * PI / 10.0)
                val x1 = cx + (cos(a) * unit * 0.54f).toFloat()
                val y1 = cy + (sin(a) * unit * 0.54f).toFloat()
                val x2 = cx + (cos(a) * unit * 0.80f).toFloat()
                val y2 = cy + (sin(a) * unit * 0.80f).toFloat()
                drawLine(theme.stageGridColor, Offset(x1, y1), Offset(x2, y2), mainStroke.width * 1.1f, StrokeCap.Round)
            }
            // Pull-cord triangle handle
            val handle = Path().apply {
                moveTo(cx, cy - unit * 0.24f)
                lineTo(cx + unit * 0.24f, cy + unit * 0.18f)
                lineTo(cx - unit * 0.24f, cy + unit * 0.18f)
                close()
            }
            drawPath(handle, Color.White, style = mainStroke)
        }

        Environment3DStyle.SHINOBI_TECH_ARENA -> {
            // Boruto: Karma Diamond Seal & Electric Arcs
            val diamond = Path().apply {
                moveTo(cx, cy - unit * 0.82f)
                lineTo(cx + unit * 0.56f, cy)
                lineTo(cx, cy + unit * 0.82f)
                lineTo(cx - unit * 0.56f, cy)
                close()
            }
            drawPath(diamond, theme.accent.copy(alpha = 0.28f))
            drawPath(diamond, theme.stageGridColor, style = mainStroke)
            val innerDiamond = Path().apply {
                moveTo(cx, cy - unit * 0.42f)
                lineTo(cx + unit * 0.28f, cy)
                lineTo(cx, cy + unit * 0.42f)
                lineTo(cx - unit * 0.28f, cy)
                close()
            }
            drawPath(innerDiamond, Color.White, style = mainStroke)
            drawLine(theme.tertiaryGlow, Offset(cx - unit * 0.92f, cy), Offset(cx - unit * 0.62f, cy), mainStroke.width, StrokeCap.Round)
            drawLine(theme.tertiaryGlow, Offset(cx + unit * 0.62f, cy), Offset(cx + unit * 0.92f, cy), mainStroke.width, StrokeCap.Round)
        }

        Environment3DStyle.STONE_WORLD_LAB -> {
            // Dr. Stone: Kingdom of Science Atomic Orbits & E=mc² Core
            for (i in 0..2) {
                val rX = unit * 0.84f
                val rY = unit * 0.34f
                drawOval(
                    color = if (i == 0) theme.stageGridColor else theme.tertiaryGlow.copy(alpha = 0.78f),
                    topLeft = Offset(cx - rX + i * unit * 0.10f, cy - rY - i * unit * 0.10f),
                    size = Size(rX * 2f - i * unit * 0.20f, rY * 2f + i * unit * 0.20f),
                    style = thinStroke
                )
            }
            drawCircle(theme.accent, radius = unit * 0.20f, center = Offset(cx, cy))
            drawCircle(Color.White, radius = unit * 0.09f, center = Offset(cx, cy))
            // Electron nodes
            listOf(
                Offset(cx + unit * 0.74f, cy - unit * 0.16f),
                Offset(cx - unit * 0.62f, cy + unit * 0.28f),
                Offset(cx + unit * 0.14f, cy - unit * 0.64f)
            ).forEach { pt ->
                drawCircle(Color.White, radius = unit * 0.08f, center = pt)
            }
        }

        Environment3DStyle.BOAR_HAT_HIGHLANDS -> {
            // Seven Deadly Sins: Dragon Sin Spiral Crest & Golden Sun Arc
            drawCircle(theme.stageGridColor.copy(alpha = 0.24f), radius = unit * 0.76f, center = Offset(cx, cy))
            drawArc(
                color = theme.stageGridColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(cx - unit * 0.68f, cy - unit * 0.68f),
                size = Size(unit * 1.36f, unit * 1.36f),
                style = mainStroke
            )
            // Twin counter slash crossed blades
            drawLine(Color.White, Offset(cx - unit * 0.56f, cy - unit * 0.56f), Offset(cx + unit * 0.56f, cy + unit * 0.56f), mainStroke.width, StrokeCap.Round)
            drawLine(theme.tertiaryGlow, Offset(cx + unit * 0.56f, cy - unit * 0.56f), Offset(cx - unit * 0.56f, cy + unit * 0.56f), mainStroke.width, StrokeCap.Round)
            drawCircle(theme.stageGridColor, radius = unit * 0.16f, center = Offset(cx, cy))
        }

        Environment3DStyle.PSYCHIC_DISTORTION_CITY -> {
            // Mob Psycho 100: 100% Concentric Psychic Distortion Waves
            for (i in 1..4) {
                val r = unit * (0.24f * i)
                drawCircle(
                    color = when (i) {
                        1 -> Color.White
                        2 -> theme.tertiaryGlow
                        3 -> theme.stageGridColor
                        else -> theme.accent
                    },
                    radius = r,
                    center = Offset(cx, cy),
                    style = if (i == 2) mainStroke else thinStroke
                )
            }
            // Energy lightning arcs radiating outward
            for (k in 0 until 6) {
                val a = k * (PI / 3.0) + 0.3
                val x1 = cx + (cos(a) * unit * 0.30f).toFloat()
                val y1 = cy + (sin(a) * unit * 0.30f).toFloat()
                val x2 = cx + (cos(a) * unit * 0.96f).toFloat()
                val y2 = cy + (sin(a) * unit * 0.96f).toFloat()
                drawLine(Color.White.copy(alpha = 0.85f), Offset(x1, y1), Offset(x2, y2), thinStroke.width, StrokeCap.Round)
            }
        }

        else -> {
            // Default glowing anime crest fallback
            drawRoundRect(
                color = theme.accent.copy(alpha = 0.25f),
                topLeft = Offset(cx - unit * 0.65f, cy - unit * 0.65f),
                size = Size(unit * 1.3f, unit * 1.3f),
                cornerRadius = CornerRadius(unit * 0.24f),
                style = mainStroke
            )
            drawCircle(Color.White, radius = unit * 0.26f, center = Offset(cx, cy), style = mainStroke)
        }
    }
}
