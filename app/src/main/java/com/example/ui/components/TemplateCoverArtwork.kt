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
import com.example.R
import com.example.data.AnimeWorkoutTemplate
import com.example.ui.theme.AntonFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val REAL_STOCK_FALLBACK_RES = setOf(
    R.drawable.img_real_strength_1795890025330,
    R.drawable.img_real_yoga_1795890026442,
    R.drawable.img_real_running_1795890031539,
    R.drawable.img_real_agility_1795890029403,
    R.drawable.img_real_lifestyle_1795890029412
)

fun hasDedicatedPosterArtwork(template: AnimeWorkoutTemplate): Boolean =
    template.posterRes !in REAL_STOCK_FALLBACK_RES

private data class PosterPalette(
    val bgTop: Color,
    val bgBottom: Color,
    val accent: Color,
    val secondary: Color,
    val inkLight: Color
)

private enum class BackdropMotif {
    TOPOGRAPHIC,
    VELOCITY_GRID,
    SUNBURST_RAYS,
    RADAR_RINGS,
    HALFTONE_MATRIX,
    DOJO_SLATS,
    CADENCE_WAVES,
    DIAMOND_LATTICE
}

private enum class DisciplineArtwork {
    PUSHUP_ARCH,
    SQUAT_POWER,
    PULL_BAR,
    HANDSTAND_BALANCE,
    CORE_PLANK,
    RUNNING_STRIDE,
    JUMP_ROPE,
    TEMPO_BARS,
    LOTUS_SUN,
    SPINE_WAVE,
    HIP_ARC,
    MARTIAL_GUARD,
    AGILITY_LADDER,
    LOAD_STRENGTH,
    STAIR_ASCENT,
    DESK_POSTURE,
    SUNRISE_HORIZON,
    MOON_RECOVERY,
    BREATH_BOX,
    FOCUS_COMPASS
}

private data class UniquePosterSpec(
    val index: Int,
    val lotNumber: String,
    val palette: PosterPalette,
    val motif: BackdropMotif,
    val artwork: DisciplineArtwork,
    val focalShiftX: Float,
    val focalShiftY: Float,
    val flipLayout: Boolean
)

/**
 * 20 distinct editorial palettes — combined with unique motifs, artwork emblems, and layout flips
 * so every single one of the 40 real-world protocols (NX-11..NX-50) looks unmistakably unique.
 */
private val EDITORIAL_PALETTES = listOf(
    // 0: Crimson Graphite
    PosterPalette(Color(0xFF18141A), Color(0xFF2D141C), Color(0xFFE11D48), Color(0xFFF59E0B), Color(0xFFF8F4EE)),
    // 1: Midnight Cobalt & Gold
    PosterPalette(Color(0xFF0E1B30), Color(0xFF1A2F4F), Color(0xFFF59E0B), Color(0xFF38BDF8), Color(0xFFF3F6FA)),
    // 2: Forest Pine & Warm Ivory
    PosterPalette(Color(0xFF10251F), Color(0xFF1B3D32), Color(0xFF34D399), Color(0xFFFBBF24), Color(0xFFF2F7F4)),
    // 3: Burnt Terracotta & Charcoal
    PosterPalette(Color(0xFF281713), Color(0xFF47231A), Color(0xFFFB7185), Color(0xFFFDBA74), Color(0xFFFAF3EE)),
    // 4: Deep Indigo & Cyan
    PosterPalette(Color(0xFF151736), Color(0xFF25285A), Color(0xFF22D3EE), Color(0xFFA78BFA), Color(0xFFF0F4FF)),
    // 5: Obsidian & Electric Lime
    PosterPalette(Color(0xFF141914), Color(0xFF232F21), Color(0xFFA3E635), Color(0xFF38BDF8), Color(0xFFF5F8F0)),
    // 6: Plum Nocturne & Coral
    PosterPalette(Color(0xFF241328), Color(0xFF3E1E44), Color(0xFFFB7185), Color(0xFFFDE047), Color(0xFFFCF2FA)),
    // 7: Ocean Teal & Sand
    PosterPalette(Color(0xFF0E2429), Color(0xFF163D46), Color(0xFF2DD4BF), Color(0xFFFCD34D), Color(0xFFF0FAF9)),
    // 8: Espresso & Amber
    PosterPalette(Color(0xFF231914), Color(0xFF3B2A1F), Color(0xFFF59E0B), Color(0xFFFB923C), Color(0xFFFAF4EC)),
    // 9: Slate Steel & Signal Red
    PosterPalette(Color(0xFF182028), Color(0xFF293644), Color(0xFFF43F5E), Color(0xFF93C5FD), Color(0xFFF2F5F8)),
    // 10: Olive Moss & Ochre
    PosterPalette(Color(0xFF1E2417), Color(0xFF333D26), Color(0xFFEAB308), Color(0xFF86EFAC), Color(0xFFF6F7F0)),
    // 11: Marine Navy & Tangerine
    PosterPalette(Color(0xFF0E1A2B), Color(0xFF183152), Color(0xFFFB923C), Color(0xFF60A5FA), Color(0xFFF3F6FB)),
    // 12: Burgundy Wine & Rose Gold
    PosterPalette(Color(0xFF2B111A), Color(0xFF4A1B2B), Color(0xFFFDA4AF), Color(0xFFFBBF24), Color(0xFFFDF2F4)),
    // 13: Arctic Petrol & Mint
    PosterPalette(Color(0xFF10232E), Color(0xFF1A3A4C), Color(0xFF5EEAD4), Color(0xFF818CF8), Color(0xFFEFF9FB)),
    // 14: Ash Graphite & Sun Yellow
    PosterPalette(Color(0xFF1B1C20), Color(0xFF2E3038), Color(0xFFFACC15), Color(0xFFF87171), Color(0xFFF7F7F5)),
    // 15: Deep Aubergine & Lavender
    PosterPalette(Color(0xFF1E142B), Color(0xFF34224A), Color(0xFFC084FC), Color(0xFF38BDF8), Color(0xFFF6F2FC)),
    // 16: Cedar Rust & Turquoise
    PosterPalette(Color(0xFF2A1914), Color(0xFF472920), Color(0xFF2DD4BF), Color(0xFFF97316), Color(0xFFFAF3EE)),
    // 17: Sapphire Dusk & Peach
    PosterPalette(Color(0xFF131D38), Color(0xFF20325E), Color(0xFFFDBA74), Color(0xFF67E8F9), Color(0xFFF3F6FC)),
    // 18: Emerald Shadow & Crimson
    PosterPalette(Color(0xFF0F241D), Color(0xFF193C30), Color(0xFFFB7185), Color(0xFF6EE7B7), Color(0xFFF1F9F5)),
    // 19: Volcanic Ink & Sky Cyan
    PosterPalette(Color(0xFF171922), Color(0xFF272B3B), Color(0xFF38BDF8), Color(0xFFF472B6), Color(0xFFF3F5FA))
)

private fun buildPosterSpec(template: AnimeWorkoutTemplate): UniquePosterSpec {
    val numDigits = template.lotCode.filter { it.isDigit() }.toIntOrNull()
        ?: (kotlin.math.abs(template.id.hashCode()) % 50 + 1)
    val zeroIdx = (numDigits - 11).coerceAtLeast(0)
    val basePalette = EDITORIAL_PALETTES[zeroIdx % EDITORIAL_PALETTES.size]
    val palette = if (zeroIdx >= EDITORIAL_PALETTES.size) {
        // Distinct inverted / shifted chroma for indices 20..39 so ZERO palettes duplicate
        PosterPalette(
            bgTop = basePalette.bgBottom,
            bgBottom = Color(
                red = (basePalette.bgTop.red * 0.72f + basePalette.accent.red * 0.14f).coerceIn(0f, 1f),
                green = (basePalette.bgTop.green * 0.72f + basePalette.accent.green * 0.14f).coerceIn(0f, 1f),
                blue = (basePalette.bgTop.blue * 0.72f + basePalette.accent.blue * 0.14f).coerceIn(0f, 1f),
                alpha = 1f
            ),
            accent = basePalette.secondary,
            secondary = basePalette.accent,
            inkLight = basePalette.inkLight
        )
    } else {
        basePalette
    }

    val motif = BackdropMotif.entries[(zeroIdx * 3 + numDigits) % BackdropMotif.entries.size]
    val artwork = pickArtworkForTemplate(template, zeroIdx)
    val shiftX = when (zeroIdx % 3) {
        0 -> 0.56f
        1 -> 0.44f
        else -> 0.50f
    }
    val shiftY = when ((zeroIdx / 3) % 3) {
        0 -> 0.42f
        1 -> 0.48f
        else -> 0.38f
    }

    return UniquePosterSpec(
        index = zeroIdx,
        lotNumber = numDigits.toString().padStart(2, '0'),
        palette = palette,
        motif = motif,
        artwork = artwork,
        focalShiftX = shiftX,
        focalShiftY = shiftY,
        flipLayout = zeroIdx % 2 == 1
    )
}

private fun pickArtworkForTemplate(template: AnimeWorkoutTemplate, index: Int): DisciplineArtwork {
    val key = "${template.id} ${template.name} ${template.focusTag}".lowercase()
    return when {
        key.contains("push") || key.contains("chest") || key.contains("dip") -> DisciplineArtwork.PUSHUP_ARCH
        key.contains("pull") || key.contains("bar") || key.contains("chin") || key.contains("back") -> DisciplineArtwork.PULL_BAR
        key.contains("handstand") || key.contains("invers") || key.contains("balance") -> DisciplineArtwork.HANDSTAND_BALANCE
        key.contains("squat") || key.contains("leg") || key.contains("glute") || key.contains("lower") -> DisciplineArtwork.SQUAT_POWER
        key.contains("core") || key.contains("plank") || key.contains("abs") -> DisciplineArtwork.CORE_PLANK
        key.contains("jump") || key.contains("rope") -> DisciplineArtwork.JUMP_ROPE
        key.contains("stair") || key.contains("hill") || key.contains("climb") -> DisciplineArtwork.STAIR_ASCENT
        key.contains("hiit") || key.contains("sprint") || key.contains("interval") || key.contains("tempo") -> DisciplineArtwork.TEMPO_BARS
        key.contains("run") || key.contains("5k") || key.contains("10k") || key.contains("jog") || key.contains("walk") || key.contains("cardio") -> DisciplineArtwork.RUNNING_STRIDE
        key.contains("spine") || key.contains("neck") || key.contains("shoulder") -> DisciplineArtwork.SPINE_WAVE
        key.contains("hip") || key.contains("hamstring") || key.contains("split") || key.contains("flex") -> DisciplineArtwork.HIP_ARC
        key.contains("yoga") || key.contains("sun") || key.contains("vinyasa") || key.contains("yin") -> DisciplineArtwork.LOTUS_SUN
        key.contains("box") || key.contains("martial") || key.contains("kick") || key.contains("combat") || key.contains("shadow") -> DisciplineArtwork.MARTIAL_GUARD
        key.contains("agility") || key.contains("footwork") || key.contains("ladder") || key.contains("athletic") -> DisciplineArtwork.AGILITY_LADDER
        key.contains("desk") || key.contains("student") || key.contains("posture") || key.contains("study") -> DisciplineArtwork.DESK_POSTURE
        key.contains("sleep") || key.contains("night") || key.contains("evening") || key.contains("wind") -> DisciplineArtwork.MOON_RECOVERY
        key.contains("morning") || key.contains("sunrise") || key.contains("wake") -> DisciplineArtwork.SUNRISE_HORIZON
        key.contains("breath") || key.contains("calm") || key.contains("stress") || key.contains("mind") -> DisciplineArtwork.BREATH_BOX
        key.contains("strength") || key.contains("dumbbell") || key.contains("kettle") || key.contains("backpack") || key.contains("full") -> DisciplineArtwork.LOAD_STRENGTH
        else -> DisciplineArtwork.entries[index % DisciplineArtwork.entries.size]
    }
}

/**
 * Renders a 100% unique visual cover for every template in the catalog:
 * - Signature Anime, Heroine & Anime Poster Templates (NX-01..NX-10, NX-51..NX-69):
 *   29 unique dedicated artwork drawables rendered crisp & aligned to TopCenter.
 * - Real-World Studio Protocols (NX-11..NX-50): 40 bespoke, individually composed editorial
 *   sports posters (unique palette + architectural backdrop + discipline vector artwork + stamp)
 *   so zero templates repeat the same image or picture.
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

    val spec = remember(template.id, template.lotCode) { buildPosterSpec(template) }

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(spec.palette.bgTop, spec.palette.bgBottom)
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawEditorialBackdrop(spec)
            drawDisciplineIllustration(spec, compact)
        }

        if (!compact) {
            Text(
                text = spec.lotNumber,
                style = TextStyle(
                    fontFamily = AntonFontFamily,
                    fontSize = 68.sp,
                    lineHeight = 68.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-2).sp
                ),
                color = spec.palette.inkLight.copy(alpha = 0.09f),
                modifier = Modifier
                    .align(if (spec.flipLayout) Alignment.TopStart else Alignment.TopEnd)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

private fun DrawScope.drawEditorialBackdrop(spec: UniquePosterSpec) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return
    val accent = spec.palette.accent
    val secondary = spec.palette.secondary
    val ink = spec.palette.inkLight
    val cx = w * spec.focalShiftX
    val cy = h * spec.focalShiftY
    val primaryRadius = (maxOf(w, h) * 0.72f).coerceAtLeast(1f)
    val secondaryRadius = (maxOf(w, h) * 0.55f).coerceAtLeast(1f)

    // Ambient radial spotlight unique to each card
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(cx, cy),
            radius = primaryRadius
        ),
        radius = primaryRadius,
        center = Offset(cx, cy)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(secondary.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(w - cx * 0.7f, h * 0.85f),
            radius = secondaryRadius
        ),
        radius = secondaryRadius,
        center = Offset(w - cx * 0.7f, h * 0.85f)
    )

    when (spec.motif) {
        BackdropMotif.TOPOGRAPHIC -> {
            for (i in 1..6) {
                val rx = w * (0.14f * i)
                val ry = h * (0.11f * i)
                drawOval(
                    color = ink.copy(alpha = 0.09f),
                    topLeft = Offset(cx - rx, cy - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
        }

        BackdropMotif.VELOCITY_GRID -> {
            val step = (w / 7f).coerceAtLeast(18f)
            var x = -h
            while (x < w + h) {
                drawLine(
                    color = ink.copy(alpha = 0.08f),
                    start = Offset(x, 0f),
                    end = Offset(x + h * (if (spec.flipLayout) -0.45f else 0.45f), h),
                    strokeWidth = 1.dp.toPx()
                )
                x += step
            }
            for (row in 1..4) {
                val y = h * (row / 5f)
                drawLine(
                    color = accent.copy(alpha = 0.10f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 0.9.dp.toPx()
                )
            }
        }

        BackdropMotif.SUNBURST_RAYS -> {
            val rayCount = 14
            val radius = maxOf(w, h) * 1.1f
            for (i in 0 until rayCount) {
                val angle = (i * (2.0 * PI / rayCount)) + (spec.index * 0.17)
                drawLine(
                    color = if (i % 2 == 0) accent.copy(alpha = 0.13f) else ink.copy(alpha = 0.07f),
                    start = Offset(cx, cy),
                    end = Offset(cx + (cos(angle) * radius).toFloat(), cy + (sin(angle) * radius).toFloat()),
                    strokeWidth = 1.5.dp.toPx()
                )
            }
        }

        BackdropMotif.RADAR_RINGS -> {
            val maxR = minOf(w, h) * 0.62f
            for (i in 1..5) {
                drawCircle(
                    color = if (i == 3) accent.copy(alpha = 0.24f) else ink.copy(alpha = 0.09f),
                    radius = maxR * (i / 5f),
                    center = Offset(cx, cy),
                    style = Stroke(width = if (i == 3) 2.dp.toPx() else 1.dp.toPx())
                )
            }
            drawLine(ink.copy(alpha = 0.09f), Offset(0f, cy), Offset(w, cy), 1.dp.toPx())
            drawLine(ink.copy(alpha = 0.09f), Offset(cx, 0f), Offset(cx, h), 1.dp.toPx())
        }

        BackdropMotif.HALFTONE_MATRIX -> {
            val cols = 9
            val rows = 6
            val dx = w / (cols + 1)
            val dy = h / (rows + 1)
            for (r in 1..rows) {
                for (c in 1..cols) {
                    val px = c * dx
                    val py = r * dy
                    val dist = kotlin.math.hypot((px - cx).toDouble(), (py - cy).toDouble()).toFloat()
                    val dotR = (3.8f - (dist / maxOf(w, h)) * 3.2f).coerceIn(1.1f, 3.8f).dp.toPx()
                    drawCircle(
                        color = if ((r + c) % 3 == 0) accent.copy(alpha = 0.20f) else ink.copy(alpha = 0.10f),
                        radius = dotR,
                        center = Offset(px, py)
                    )
                }
            }
        }

        BackdropMotif.DOJO_SLATS -> {
            val slats = 9
            val slatW = w / slats
            for (i in 0 until slats) {
                val x = i * slatW
                if (i % 2 == 0) {
                    drawRect(
                        color = ink.copy(alpha = 0.04f),
                        topLeft = Offset(x, 0f),
                        size = Size(slatW * 0.55f, h)
                    )
                }
                drawLine(
                    color = ink.copy(alpha = 0.08f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1.dp.toPx()
                )
            }
            drawRect(
                color = accent.copy(alpha = 0.18f),
                topLeft = Offset(if (spec.flipLayout) w * 0.08f else w * 0.78f, 0f),
                size = Size(w * 0.14f, h)
            )
        }

        BackdropMotif.CADENCE_WAVES -> {
            for (wave in 0..4) {
                val path = Path()
                val baseY = h * (0.20f + wave * 0.16f)
                val amp = h * (0.045f + (wave % 2) * 0.02f)
                val phase = spec.index * 0.6f + wave * 0.9f
                val steps = 28
                for (s in 0..steps) {
                    val t = s / steps.toFloat()
                    val x = w * t
                    val y = baseY + sin(t * 2f * PI.toFloat() * 1.5f + phase) * amp
                    if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = if (wave == 2) accent.copy(alpha = 0.28f) else ink.copy(alpha = 0.10f),
                    style = Stroke(width = if (wave == 2) 2.2.dp.toPx() else 1.1.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        BackdropMotif.DIAMOND_LATTICE -> {
            val cell = minOf(w, h) * 0.28f
            val cols = (w / cell).toInt() + 2
            val rows = (h / cell).toInt() + 2
            for (r in 0..rows) {
                for (c in 0..cols) {
                    val ox = c * cell
                    val oy = r * cell
                    val p = Path().apply {
                        moveTo(ox, oy - cell * 0.42f)
                        lineTo(ox + cell * 0.42f, oy)
                        lineTo(ox, oy + cell * 0.42f)
                        lineTo(ox - cell * 0.42f, oy)
                        close()
                    }
                    drawPath(
                        path = p,
                        color = if ((r + c) % 4 == 0) secondary.copy(alpha = 0.18f) else ink.copy(alpha = 0.07f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
        }
    }

    // Crisp editorial architectural framing bar on one edge
    val barX = if (spec.flipLayout) w - 5.dp.toPx() else 0f
    drawRect(
        color = accent,
        topLeft = Offset(barX, 0f),
        size = Size(5.dp.toPx(), h)
    )
}

private fun DrawScope.drawDisciplineIllustration(spec: UniquePosterSpec, compact: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * spec.focalShiftX
    val cy = h * (if (compact) 0.50f else 0.44f)
    val unit = minOf(w, h) * (if (compact) 0.34f else 0.30f)
    val accent = spec.palette.accent
    val secondary = spec.palette.secondary
    val ink = spec.palette.inkLight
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

    // Subtle geometric backing medallion
    drawCircle(
        color = ink.copy(alpha = 0.08f),
        radius = unit * 1.18f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = accent.copy(alpha = 0.45f),
        radius = unit * 1.18f,
        center = Offset(cx, cy),
        style = thinStroke
    )

    when (spec.artwork) {
        DisciplineArtwork.PUSHUP_ARCH -> {
            val floorY = cy + unit * 0.55f
            drawLine(secondary, Offset(cx - unit, floorY), Offset(cx + unit, floorY), thinStroke.width)
            // Athletic push-up silhouette
            drawCircle(ink, radius = unit * 0.16f, center = Offset(cx + unit * 0.58f, cy - unit * 0.14f))
            val body = Path().apply {
                moveTo(cx - unit * 0.72f, floorY - unit * 0.04f)
                lineTo(cx + unit * 0.42f, cy - unit * 0.08f)
                lineTo(cx + unit * 0.38f, floorY - unit * 0.04f)
            }
            drawPath(body, ink, style = mainStroke)
            // Upward power chevrons
            for (i in 0..1) {
                val ay = cy - unit * (0.45f + i * 0.24f)
                val arrow = Path().apply {
                    moveTo(cx - unit * 0.22f, ay + unit * 0.12f)
                    lineTo(cx, ay)
                    lineTo(cx + unit * 0.22f, ay + unit * 0.12f)
                }
                drawPath(arrow, accent, style = mainStroke)
            }
        }

        DisciplineArtwork.SQUAT_POWER -> {
            drawCircle(ink, radius = unit * 0.16f, center = Offset(cx, cy - unit * 0.58f))
            val figure = Path().apply {
                moveTo(cx - unit * 0.48f, cy - unit * 0.32f)
                lineTo(cx + unit * 0.48f, cy - unit * 0.32f)
                moveTo(cx, cy - unit * 0.38f)
                lineTo(cx - unit * 0.10f, cy + unit * 0.12f)
                lineTo(cx - unit * 0.44f, cy + unit * 0.24f)
                lineTo(cx - unit * 0.36f, cy + unit * 0.66f)
                moveTo(cx - unit * 0.10f, cy + unit * 0.12f)
                lineTo(cx + unit * 0.36f, cy + unit * 0.24f)
                lineTo(cx + unit * 0.38f, cy + unit * 0.66f)
            }
            drawPath(figure, ink, style = mainStroke)
            drawArc(
                color = accent,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - unit * 0.92f, cy - unit * 0.88f),
                size = Size(unit * 1.84f, unit * 1.50f),
                style = thinStroke
            )
        }

        DisciplineArtwork.PULL_BAR -> {
            val barY = cy - unit * 0.58f
            drawLine(accent, Offset(cx - unit * 0.95f, barY), Offset(cx + unit * 0.95f, barY), mainStroke.width * 1.3f, StrokeCap.Round)
            // Dual gym rings
            listOf(-0.46f, 0.46f).forEach { dx ->
                val rx = cx + unit * dx
                drawLine(secondary, Offset(rx, barY), Offset(rx, cy - unit * 0.08f), thinStroke.width)
                drawCircle(ink, radius = unit * 0.20f, center = Offset(rx, cy + unit * 0.12f), style = mainStroke)
            }
            // Center impulse arrow
            drawLine(accent, Offset(cx, cy + unit * 0.66f), Offset(cx, cy - unit * 0.22f), mainStroke.width, StrokeCap.Round)
            val tip = Path().apply {
                moveTo(cx - unit * 0.18f, cy - unit * 0.04f)
                lineTo(cx, cy - unit * 0.24f)
                lineTo(cx + unit * 0.18f, cy - unit * 0.04f)
            }
            drawPath(tip, accent, style = mainStroke)
        }

        DisciplineArtwork.HANDSTAND_BALANCE -> {
            // Vertical plumb line
            drawLine(secondary.copy(alpha = 0.6f), Offset(cx, cy - unit * 0.9f), Offset(cx, cy + unit * 0.78f), thinStroke.width)
            val floorY = cy + unit * 0.68f
            drawLine(accent, Offset(cx - unit * 0.75f, floorY), Offset(cx + unit * 0.75f, floorY), mainStroke.width, StrokeCap.Round)
            // Inverted handstand silhouette
            drawCircle(ink, radius = unit * 0.14f, center = Offset(cx, cy + unit * 0.34f))
            val pose = Path().apply {
                moveTo(cx - unit * 0.22f, floorY)
                lineTo(cx, cy + unit * 0.12f)
                lineTo(cx + unit * 0.22f, floorY)
                moveTo(cx, cy + unit * 0.12f)
                lineTo(cx, cy - unit * 0.30f)
                lineTo(cx - unit * 0.24f, cy - unit * 0.74f)
                moveTo(cx, cy - unit * 0.30f)
                lineTo(cx + unit * 0.24f, cy - unit * 0.74f)
            }
            drawPath(pose, ink, style = mainStroke)
        }

        DisciplineArtwork.CORE_PLANK -> {
            // Core stability hexagonal frame + horizontal plank beam
            drawRoundRect(
                color = secondary.copy(alpha = 0.45f),
                topLeft = Offset(cx - unit * 0.85f, cy - unit * 0.44f),
                size = Size(unit * 1.7f, unit * 0.88f),
                cornerRadius = CornerRadius(unit * 0.18f),
                style = thinStroke
            )
            drawLine(accent, Offset(cx - unit * 0.68f, cy), Offset(cx + unit * 0.68f, cy), mainStroke.width * 1.4f, StrokeCap.Round)
            listOf(-0.42f, 0f, 0.42f).forEach { dx ->
                drawCircle(ink, radius = unit * 0.10f, center = Offset(cx + unit * dx, cy))
            }
            drawLine(ink, Offset(cx - unit * 0.52f, cy + unit * 0.32f), Offset(cx + unit * 0.52f, cy + unit * 0.32f), thinStroke.width)
        }

        DisciplineArtwork.RUNNING_STRIDE -> {
            // Angled track lanes
            for (i in 0..2) {
                val y = cy + unit * (0.48f + i * 0.15f)
                drawLine(
                    color = if (i == 0) accent else secondary.copy(alpha = 0.55f),
                    start = Offset(cx - unit * 0.92f, y),
                    end = Offset(cx + unit * 0.92f, y - unit * 0.12f),
                    strokeWidth = thinStroke.width,
                    cap = StrokeCap.Round
                )
            }
            // Dynamic runner silhouette
            drawCircle(ink, radius = unit * 0.15f, center = Offset(cx + unit * 0.24f, cy - unit * 0.54f))
            val runner = Path().apply {
                moveTo(cx + unit * 0.16f, cy - unit * 0.34f)
                lineTo(cx - unit * 0.04f, cy + unit * 0.04f)
                lineTo(cx + unit * 0.42f, cy + unit * 0.18f)
                lineTo(cx + unit * 0.26f, cy + unit * 0.44f)
                moveTo(cx - unit * 0.04f, cy + unit * 0.04f)
                lineTo(cx - unit * 0.46f, cy + unit * 0.38f)
                moveTo(cx + unit * 0.12f, cy - unit * 0.22f)
                lineTo(cx + unit * 0.52f, cy - unit * 0.18f)
                moveTo(cx + unit * 0.12f, cy - unit * 0.22f)
                lineTo(cx - unit * 0.34f, cy - unit * 0.06f)
            }
            drawPath(runner, ink, style = mainStroke)
        }

        DisciplineArtwork.JUMP_ROPE -> {
            val rope = Path().apply {
                moveTo(cx - unit * 0.62f, cy + unit * 0.08f)
                cubicTo(
                    cx - unit * 0.82f, cy - unit * 0.92f,
                    cx + unit * 0.82f, cy - unit * 0.92f,
                    cx + unit * 0.62f, cy + unit * 0.08f
                )
                cubicTo(
                    cx + unit * 0.45f, cy + unit * 0.84f,
                    cx - unit * 0.45f, cy + unit * 0.84f,
                    cx - unit * 0.62f, cy + unit * 0.08f
                )
            }
            drawPath(rope, accent, style = mainStroke)
            drawCircle(ink, radius = unit * 0.14f, center = Offset(cx, cy - unit * 0.36f))
            drawLine(ink, Offset(cx, cy - unit * 0.16f), Offset(cx, cy + unit * 0.36f), mainStroke.width, StrokeCap.Round)
            drawLine(secondary, Offset(cx - unit * 0.34f, cy + unit * 0.02f), Offset(cx + unit * 0.34f, cy + unit * 0.02f), mainStroke.width, StrokeCap.Round)
        }

        DisciplineArtwork.TEMPO_BARS -> {
            val heights = listOf(0.36f, 0.74f, 0.52f, 0.96f, 0.62f, 0.84f, 0.44f)
            val barW = (unit * 1.75f) / (heights.size * 1.55f)
            val startX = cx - unit * 0.85f
            val baseY = cy + unit * 0.58f
            heights.forEachIndexed { idx, frac ->
                val x = startX + idx * barW * 1.55f
                val bh = unit * 1.18f * frac
                drawRoundRect(
                    color = when {
                        idx == 3 -> accent
                        idx % 2 == 0 -> ink.copy(alpha = 0.85f)
                        else -> secondary
                    },
                    topLeft = Offset(x, baseY - bh),
                    size = Size(barW, bh),
                    cornerRadius = CornerRadius(barW * 0.25f)
                )
            }
        }

        DisciplineArtwork.LOTUS_SUN -> {
            // Radiant sunrise halo
            drawCircle(accent.copy(alpha = 0.24f), radius = unit * 0.72f, center = Offset(cx, cy - unit * 0.08f))
            drawCircle(accent, radius = unit * 0.56f, center = Offset(cx, cy - unit * 0.08f), style = thinStroke)
            // Minimalist lotus petals
            val petals = listOf(-0.46f, 0f, 0.46f)
            petals.forEach { dx ->
                val p = Path().apply {
                    moveTo(cx, cy + unit * 0.52f)
                    quadraticTo(cx + unit * dx * 1.4f, cy - unit * 0.12f, cx + unit * dx, cy - unit * 0.46f)
                    quadraticTo(cx + unit * dx * 0.2f, cy + unit * 0.08f, cx, cy + unit * 0.52f)
                }
                drawPath(p, if (dx == 0f) ink else secondary, style = mainStroke)
            }
            drawLine(ink, Offset(cx - unit * 0.65f, cy + unit * 0.58f), Offset(cx + unit * 0.65f, cy + unit * 0.58f), mainStroke.width, StrokeCap.Round)
        }

        DisciplineArtwork.SPINE_WAVE -> {
            val spine = Path().apply {
                moveTo(cx - unit * 0.18f, cy - unit * 0.76f)
                cubicTo(cx + unit * 0.46f, cy - unit * 0.30f, cx - unit * 0.46f, cy + unit * 0.25f, cx + unit * 0.18f, cy + unit * 0.74f)
            }
            drawPath(spine, accent, style = mainStroke)
            for (i in 0..5) {
                val t = i / 5f
                val y = cy - unit * 0.72f + t * unit * 1.44f
                val x = cx + sin(t * PI.toFloat() * 2f) * unit * 0.22f
                drawCircle(ink, radius = unit * 0.09f, center = Offset(x, y))
            }
        }

        DisciplineArtwork.HIP_ARC -> {
            for (i in 0..2) {
                val r = unit * (0.45f + i * 0.26f)
                drawArc(
                    color = when (i) {
                        0 -> ink
                        1 -> accent
                        else -> secondary
                    },
                    startAngle = 150f + i * 24f,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = Offset(cx - r, cy - r),
                    size = Size(r * 2f, r * 2f),
                    style = mainStroke
                )
            }
            drawCircle(ink, radius = unit * 0.12f, center = Offset(cx, cy))
        }

        DisciplineArtwork.MARTIAL_GUARD -> {
            // Kinetic strike arcs + diamond dojo crest
            val crest = Path().apply {
                moveTo(cx, cy - unit * 0.74f)
                lineTo(cx + unit * 0.66f, cy)
                lineTo(cx, cy + unit * 0.74f)
                lineTo(cx - unit * 0.66f, cy)
                close()
            }
            drawPath(crest, secondary, style = thinStroke)
            // Dynamic diagonal slash + twin fists emblem
            drawLine(accent, Offset(cx - unit * 0.68f, cy + unit * 0.48f), Offset(cx + unit * 0.68f, cy - unit * 0.48f), mainStroke.width * 1.4f, StrokeCap.Round)
            drawCircle(ink, radius = unit * 0.20f, center = Offset(cx - unit * 0.26f, cy - unit * 0.18f), style = mainStroke)
            drawCircle(ink, radius = unit * 0.20f, center = Offset(cx + unit * 0.26f, cy + unit * 0.18f), style = mainStroke)
        }

        DisciplineArtwork.AGILITY_LADDER -> {
            val leftX = cx - unit * 0.42f
            val rightX = cx + unit * 0.42f
            val topY = cy - unit * 0.74f
            val botY = cy + unit * 0.74f
            drawLine(ink.copy(alpha = 0.75f), Offset(leftX, topY), Offset(leftX, botY), thinStroke.width)
            drawLine(ink.copy(alpha = 0.75f), Offset(rightX, topY), Offset(rightX, botY), thinStroke.width)
            for (r in 0..4) {
                val ry = topY + r * ((botY - topY) / 4f)
                drawLine(secondary, Offset(leftX, ry), Offset(rightX, ry), thinStroke.width)
            }
            // Zigzag footwork path
            val zig = Path().apply {
                moveTo(cx - unit * 0.56f, botY - unit * 0.10f)
                lineTo(cx + unit * 0.20f, cy + unit * 0.22f)
                lineTo(cx - unit * 0.22f, cy - unit * 0.18f)
                lineTo(cx + unit * 0.52f, topY + unit * 0.12f)
            }
            drawPath(zig, accent, style = mainStroke)
        }

        DisciplineArtwork.LOAD_STRENGTH -> {
            // Precision barbell / strength plates emblem
            drawLine(ink, Offset(cx - unit * 0.92f, cy), Offset(cx + unit * 0.92f, cy), mainStroke.width * 1.25f, StrokeCap.Round)
            listOf(-0.62f, 0.62f).forEach { dx ->
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(cx + unit * dx - unit * 0.11f, cy - unit * 0.48f),
                    size = Size(unit * 0.22f, unit * 0.96f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            }
            listOf(-0.80f, 0.80f).forEach { dx ->
                drawRoundRect(
                    color = secondary,
                    topLeft = Offset(cx + unit * dx - unit * 0.08f, cy - unit * 0.34f),
                    size = Size(unit * 0.16f, unit * 0.68f),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
            }
            drawCircle(ink, radius = unit * 0.14f, center = Offset(cx, cy), style = thinStroke)
        }

        DisciplineArtwork.STAIR_ASCENT -> {
            val steps = Path().apply {
                moveTo(cx - unit * 0.78f, cy + unit * 0.64f)
                lineTo(cx - unit * 0.38f, cy + unit * 0.64f)
                lineTo(cx - unit * 0.38f, cy + unit * 0.24f)
                lineTo(cx + unit * 0.02f, cy + unit * 0.24f)
                lineTo(cx + unit * 0.02f, cy - unit * 0.16f)
                lineTo(cx + unit * 0.42f, cy - unit * 0.16f)
                lineTo(cx + unit * 0.42f, cy - unit * 0.56f)
                lineTo(cx + unit * 0.82f, cy - unit * 0.56f)
            }
            drawPath(steps, ink, style = mainStroke)
            // Ascent vector arrow
            drawLine(accent, Offset(cx - unit * 0.68f, cy + unit * 0.24f), Offset(cx + unit * 0.40f, cy - unit * 0.72f), mainStroke.width, StrokeCap.Round)
            drawCircle(secondary, radius = unit * 0.13f, center = Offset(cx + unit * 0.60f, cy - unit * 0.74f))
        }

        DisciplineArtwork.DESK_POSTURE -> {
            // Upright spine plumb line + shoulder level T-bar
            drawLine(accent, Offset(cx, cy - unit * 0.76f), Offset(cx, cy + unit * 0.72f), mainStroke.width, StrokeCap.Round)
            drawLine(ink, Offset(cx - unit * 0.64f, cy - unit * 0.22f), Offset(cx + unit * 0.64f, cy - unit * 0.22f), mainStroke.width, StrokeCap.Round)
            drawCircle(ink, radius = unit * 0.17f, center = Offset(cx, cy - unit * 0.58f), style = mainStroke)
            drawArc(
                color = secondary,
                startAngle = 210f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(cx - unit * 0.76f, cy - unit * 0.14f),
                size = Size(unit * 1.52f, unit * 1.0f),
                style = thinStroke
            )
        }

        DisciplineArtwork.SUNRISE_HORIZON -> {
            val horY = cy + unit * 0.22f
            drawArc(
                color = accent,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - unit * 0.52f, horY - unit * 0.52f),
                size = Size(unit * 1.04f, unit * 1.04f)
            )
            drawLine(ink, Offset(cx - unit * 0.92f, horY), Offset(cx + unit * 0.92f, horY), mainStroke.width, StrokeCap.Round)
            drawLine(secondary, Offset(cx - unit * 0.66f, horY + unit * 0.24f), Offset(cx + unit * 0.66f, horY + unit * 0.24f), thinStroke.width, StrokeCap.Round)
            drawLine(secondary.copy(alpha = 0.6f), Offset(cx - unit * 0.40f, horY + unit * 0.44f), Offset(cx + unit * 0.40f, horY + unit * 0.44f), thinStroke.width, StrokeCap.Round)
        }

        DisciplineArtwork.MOON_RECOVERY -> {
            drawCircle(accent, radius = unit * 0.56f, center = Offset(cx - unit * 0.08f, cy - unit * 0.08f))
            drawCircle(spec.palette.bgTop, radius = unit * 0.48f, center = Offset(cx + unit * 0.18f, cy - unit * 0.22f))
            // Calm stars
            listOf(Offset(cx + unit * 0.54f, cy - unit * 0.44f), Offset(cx + unit * 0.66f, cy + unit * 0.06f), Offset(cx - unit * 0.58f, cy + unit * 0.44f)).forEach { pt ->
                drawCircle(ink, radius = unit * 0.07f, center = pt)
            }
            // Rest wave
            val wave = Path().apply {
                moveTo(cx - unit * 0.78f, cy + unit * 0.62f)
                quadraticTo(cx - unit * 0.32f, cy + unit * 0.42f, cx, cy + unit * 0.62f)
                quadraticTo(cx + unit * 0.32f, cy + unit * 0.82f, cx + unit * 0.78f, cy + unit * 0.62f)
            }
            drawPath(wave, secondary, style = mainStroke)
        }

        DisciplineArtwork.BREATH_BOX -> {
            val boxSize = unit * 1.16f
            drawRoundRect(
                color = ink,
                topLeft = Offset(cx - boxSize / 2f, cy - boxSize / 2f),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(unit * 0.14f),
                style = mainStroke
            )
            val inner = boxSize * 0.56f
            drawRoundRect(
                color = accent,
                topLeft = Offset(cx - inner / 2f, cy - inner / 2f),
                size = Size(inner, inner),
                cornerRadius = CornerRadius(unit * 0.10f),
                style = thinStroke
            )
            // 4 corner breath anchor dots (Inhale / Hold / Exhale / Hold)
            listOf(
                Offset(cx - boxSize / 2f, cy - boxSize / 2f),
                Offset(cx + boxSize / 2f, cy - boxSize / 2f),
                Offset(cx + boxSize / 2f, cy + boxSize / 2f),
                Offset(cx - boxSize / 2f, cy + boxSize / 2f)
            ).forEach { corner ->
                drawCircle(secondary, radius = unit * 0.10f, center = corner)
            }
        }

        DisciplineArtwork.FOCUS_COMPASS -> {
            drawCircle(ink, radius = unit * 0.68f, center = Offset(cx, cy), style = thinStroke)
            val needle = Path().apply {
                moveTo(cx, cy - unit * 0.76f)
                lineTo(cx + unit * 0.22f, cy)
                lineTo(cx, cy + unit * 0.76f)
                lineTo(cx - unit * 0.22f, cy)
                close()
            }
            drawPath(needle, accent, style = mainStroke)
            drawCircle(secondary, radius = unit * 0.14f, center = Offset(cx, cy))
        }
    }
}
