package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.AnimeTemplateCatalog
import com.example.data.AnimeWorkoutTemplate
import com.example.data.DietCatalog
import com.example.data.onGoogleSignInClicked
import com.example.i18n.LocalStrings
import com.example.ui.components.TemplateCoverArtwork
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MartianMonoFontFamily
import com.example.ui.theme.NexusCream
import com.example.ui.theme.NexusDarkLoam
import com.example.ui.theme.NexusDeepRed
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusInk
import com.example.ui.theme.NexusOffWhite
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val EditorialEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val HairlineInk16 = NexusInk.copy(alpha = 0.16f)
private val HairlineInk08 = NexusInk.copy(alpha = 0.08f)
private val MutedInk56 = NexusInk.copy(alpha = 0.56f)

private const val KEY_STAGE_1_HERO = "stage_1_hero"
private const val KEY_STAGE_2_MANIFESTO = "stage_2_manifesto"
private const val KEY_STAGE_3_RAIL = "stage_3_rail"
private const val KEY_STAGE_4_ARTIFACT = "stage_4_artifact"
private const val KEY_STAGE_5_SEASONS = "stage_5_seasons"
private const val KEY_STAGE_6_INDEX_HEADER = "stage_6_index_header"
private const val KEY_STAGE_7_FAQS = "stage_7_faqs"
private const val KEY_STAGE_8_FOOTER = "stage_8_footer"

private val EditorialMonoStyle = TextStyle(
    fontFamily = MartianMonoFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 10.5.sp,
    lineHeight = 14.sp,
    letterSpacing = 1.9.sp
)

/**
 * Computes a smooth 0f..1f scroll progress for a specific [LazyColumn] stage item based on its
 * position inside the viewport, without mutating layout coordinates via onGloballyPositioned.
 */
private fun LazyListState.stageProgress(
    targetKey: String,
    targetIndex: Int,
    reducedMotion: Boolean,
    reducedFallback: Float = 1f
): Float {
    if (reducedMotion) return reducedFallback
    val info = layoutInfo
    val viewportHeight = (info.viewportEndOffset - info.viewportStartOffset).coerceAtLeast(1)
    val item = info.visibleItemsInfo.firstOrNull { it.key == targetKey }
    if (item != null) {
        val travel = (viewportHeight + item.size * 0.4f).coerceAtLeast(1f)
        return ((viewportHeight - item.offset) / travel).coerceIn(0f, 1f)
    }
    return if (firstVisibleItemIndex > targetIndex) 1f else 0f
}

/**
 * Per-word staggered reveal headline rising 0.42em on a 38ms incremental delay
 * (instant/static when reducedMotion is enabled).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StaggeredWordHeading(
    text: String,
    style: TextStyle,
    color: Color,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val words = remember(text) { text.split(" ") }
    var triggered by remember(text) { mutableStateOf(reducedMotion) }
    LaunchedEffect(text, reducedMotion) {
        if (!reducedMotion) {
            delay(60)
            triggered = true
        }
    }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        words.forEachIndexed { idx, word ->
            val anim by animateFloatAsState(
                targetValue = if (triggered || reducedMotion) 1f else 0f,
                animationSpec = tween(
                    durationMillis = if (reducedMotion) 0 else 440,
                    delayMillis = if (reducedMotion) 0 else idx * 38,
                    easing = EditorialEase
                ),
                label = "word_rise_$idx"
            )
            Text(
                text = word,
                style = style,
                color = color,
                modifier = Modifier.graphicsLayer {
                    alpha = anim
                    translationY = (1f - anim) * 14f
                }
            )
        }
    }
}

/**
 * Isolated ambient Canvas for Stage 1 so the infinite animation only invalidates the draw phase
 * and never triggers recompositions of the LandingScreen tree.
 */
@Composable
private fun HeroDriftCanvas(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val ambientState = if (reducedMotion) {
        null
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "hero_drift")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "hero_ambient_time"
        )
    }

    Canvas(modifier = modifier) {
        val t = ambientState?.value ?: 0f
        val cols = 10
        val rows = 14
        val cellW = size.width / cols
        val cellH = size.height / rows
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val idx = r * cols + c
                val driftX = sin(t + idx * 0.37f) * 8f
                val driftY = sin(t * 0.8f + idx * 0.21f) * 5f
                val strokeAlpha = 0.05f + ((sin(t + idx * 0.63f) + 1f) * 0.5f) * 0.14f
                val cx = (c + 0.5f) * cellW + driftX
                val cy = (r + 0.5f) * cellH + driftY
                val strokeLen = cellW * 0.46f
                drawLine(
                    color = NexusHotRed.copy(alpha = strokeAlpha),
                    start = Offset(cx - strokeLen * 0.5f, cy),
                    end = Offset(cx + strokeLen * 0.5f, cy),
                    strokeWidth = 2.2f
                )
            }
        }
    }
}

/**
 * Isolated ambient Canvas for Stage 5 that reuses a single [Path] object across all 22 contour
 * lines and reads the animation strictly inside the draw lambda (zero per-frame allocations).
 */
@Composable
private fun SeasonContourCanvas(
    reducedMotion: Boolean,
    seasonParallaxY: Float,
    seasonScale: Float,
    modifier: Modifier = Modifier
) {
    val ambientState = if (reducedMotion) {
        null
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "season_contour")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "season_ambient_time"
        )
    }
    val reusablePath = remember { Path() }

    Canvas(
        modifier = modifier.graphicsLayer {
            translationY = size.height * seasonParallaxY
            scaleX = seasonScale
            scaleY = seasonScale
        }
    ) {
        val t = ambientState?.value ?: 0f
        val lineCount = 22
        val steps = 28
        for (i in 0 until lineCount) {
            val isFifthRed = (i + 1) % 5 == 0
            val baseY = (i.toFloat() / (lineCount - 1)) * size.height
            reusablePath.reset()
            reusablePath.moveTo(0f, baseY)
            for (s in 1..steps) {
                val x = (s.toFloat() / steps) * size.width
                val primary = sin(s * 0.34f + t + i * 0.32f) * 11f
                val harmonic = sin(s * 0.14f - t * 0.55f + i * 0.6f) * 7f
                reusablePath.lineTo(x, baseY + primary + harmonic)
            }
            drawPath(
                path = reusablePath,
                color = if (isFifthRed) NexusHotRed.copy(alpha = 0.52f) else NexusInk.copy(alpha = 0.13f),
                style = Stroke(width = if (isFifthRed) 1.8f else 1.1f)
            )
        }
    }
}

/**
 * Warm Print Editorial 5-Stage Scroll-Choreographed Landing Page (Fallow Row Register),
 * lazily virtualized in a [LazyColumn] for instant cold-start rendering and 60–120 FPS scrolling
 * on mobile phones.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LandingScreen(
    isSignedIn: Boolean,
    reducedMotion: Boolean,
    onStartJourney: () -> Unit,
    onOpenChapter: (String) -> Unit,
    onOpenTemplate: (String) -> Unit = { onStartJourney() },
    onOpenDiet: () -> Unit = { onStartJourney() },
    onOpenPrivacyHelp: () -> Unit
) {
    val strings = LocalStrings.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val templates = remember { AnimeTemplateCatalog.templates }

    var manualArtifactPhase by remember { mutableIntStateOf(-1) }
    var manualSeasonIndex by remember { mutableIntStateOf(-1) }
    var expandedFaq by remember { mutableIntStateOf(0) }

    val cues = remember {
        listOf(
            "01 • SELECT PROTOCOL" to "Pick Sung Jin-Woo, Toji Fushiguro, or beginner yoga — scaled safely to your current energy.",
            "02 • VERIFY ENERGY & DIET" to "Pair training with balanced home-cooked Vegetarian or High-Protein meals & hydration.",
            "03 • LOG & EVOLVE" to "Every completed session or rest day advances fictional XP and evolves your 3D anime companion.",
            "04 • TEAR & BEGIN" to "Open your personalized weekly routine directly inside the Planner & Gemini Coach."
        )
    }

    val seasonChapters = remember {
        listOf(
            Triple("begin", "01 • BEGIN", "Gentle yoga, mobility flow, and beginner 10% protocol scaling."),
            Triple("build", "02 • BUILD", "Sung Jin-Woo & Toji templates, weekly planner routing & diet fuel."),
            Triple("restore", "03 • RESTORE", "Breath mastery, hydration plans, and zero-guilt recovery days.")
        )
    }

    val faqs = remember {
        listOf(
            "Are the Sung Jin-Woo & Toji templates beginner-safe?" to "Yes. Every anime template includes Beginner, Steady, and Hero scaling tiers plus mandatory rest days so teens and beginners progress safely.",
            "How do the Diet Plans work?" to "Each protocol pairs with a balanced Vegetarian or Egg/Non-Veg home-cooked meal guide focused on hydration, energy, and zero restrictive dieting.",
            "Is the AI Coach medical advice?" to "Never. NEXUS AI offers movement education and routine drafting only. For pain, injury, or medical questions, always consult a healthcare professional.",
            "Does my data sync across sessions?" to "Yes. Routines, weekly planner days, daily tasks, XP rank, and anime companions sync securely to your account via Google Sign-In."
        )
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(NexusCream)
            .testTag("landing_scroll_container")
    ) {
        // =================================================================
        // STAGE 1 — POSTER HERO ON DARK LOAM (#241A12) WITH 3 VARIABLES
        // =================================================================
        item(key = KEY_STAGE_1_HERO) {
            val heroProgress by remember(reducedMotion) {
                derivedStateOf {
                    if (reducedMotion) 0f
                    else if (listState.firstVisibleItemIndex > 0) 1f
                    else (listState.firstVisibleItemScrollOffset / 720f).coerceIn(0f, 1f)
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(640.dp)
                    .background(NexusDarkLoam)
                    .clipToBounds()
            ) {
                val heroWidthDp = maxWidth
                val brandChars = "NEXUS FITNESS".length
                val computedPosterSp = min(
                    86f,
                    ((heroWidthDp.value * 0.90f) / (brandChars * 0.46f)).coerceAtLeast(38f)
                )
                val eyebrowSp = min(22f, computedPosterSp * 0.27f)

                val heroTypeY = if (reducedMotion) 0f else with(density) { (-90.dp * heroProgress).toPx() }
                val heroTypeScale = if (reducedMotion) 1f else (1f - 0.26f * heroProgress)
                val heroTypeAlpha = if (reducedMotion) 1f else (1f - heroProgress).coerceIn(0f, 1f)

                HeroDriftCanvas(
                    reducedMotion = reducedMotion,
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(Modifier.height(8.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                translationY = heroTypeY
                                scaleX = heroTypeScale
                                scaleY = heroTypeScale
                                alpha = heroTypeAlpha
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "MOVEMENT, DIET & RPG DISCIPLINE",
                            style = TextStyle(
                                fontFamily = AntonFontFamily,
                                fontSize = eyebrowSp.sp,
                                lineHeight = (eyebrowSp * 0.96f).sp,
                                letterSpacing = 1.4.sp
                            ),
                            color = NexusCream,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = NexusOffWhite)) { append("NEXUS ") }
                                withStyle(SpanStyle(color = NexusHotRed)) { append("FITNESS") }
                            },
                            style = TextStyle(
                                fontFamily = AntonFontFamily,
                                fontSize = computedPosterSp.sp,
                                lineHeight = (computedPosterSp * 0.86f).sp,
                                letterSpacing = (-1.2).sp
                            ),
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Sung Jin-Woo & Toji Fushiguro inspired protocols, balanced home-cooked diet plans, yoga recovery, and Gemini coaching.",
                            style = TextStyle(
                                fontFamily = InterFontFamily,
                                fontSize = 14.sp,
                                lineHeight = 21.sp
                            ),
                            color = NexusCream.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        Spacer(Modifier.height(22.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = onStartJourney,
                                shape = RectangleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = NexusHotRed),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("landing_start_journey_btn")
                            ) {
                                Text(
                                    text = (if (isSignedIn) "OPEN APP" else strings.startJourney).uppercase(),
                                    style = EditorialMonoStyle.copy(fontWeight = FontWeight.Bold),
                                    color = NexusOffWhite
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = NexusOffWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            OutlinedButton(
                                onClick = { scope.launch { listState.animateScrollToItem(2) } },
                                shape = RectangleShape,
                                border = BorderStroke(1.5.dp, NexusCream),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("landing_explore_features_btn")
                            ) {
                                Text(
                                    text = "TEMPLATES",
                                    style = EditorialMonoStyle,
                                    color = NexusCream
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = heroTypeAlpha },
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${templates.size} TEMPLATES", style = EditorialMonoStyle, color = NexusCream.copy(alpha = 0.72f))
                        Text("05 DIET PLANS", style = EditorialMonoStyle, color = NexusCream.copy(alpha = 0.72f))
                        Text("SCROLL TO READ", style = EditorialMonoStyle, color = NexusHotRed)
                    }
                }
            }
        }

        // =================================================================
        // STAGE 2 — CLIP-WIPE MANIFESTO ON CREAM (#E7E2D8)
        // =================================================================
        item(key = KEY_STAGE_2_MANIFESTO) {
            val manifestoWipe by remember(reducedMotion) {
                derivedStateOf {
                    listState.stageProgress(
                        targetKey = KEY_STAGE_2_MANIFESTO,
                        targetIndex = 1,
                        reducedMotion = reducedMotion,
                        reducedFallback = 1f
                    )
                }
            }
            val manifestoScale = if (reducedMotion) 1f else (1f + 0.05f * manifestoWipe)
            val manifestoSentence = "STRENGTH GROWS FROM DAILY RHYTHM, HONEST FUEL, AND ZERO-GUILT REST."
            val manifestoStyle = remember {
                TextStyle(
                    fontFamily = AntonFontFamily,
                    fontSize = 40.sp,
                    lineHeight = 36.sp,
                    letterSpacing = (-0.8).sp
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NexusCream)
                    .padding(horizontal = 22.dp, vertical = 64.dp)
            ) {
                Text(
                    text = "02 // MANIFESTO — WIPE ${(manifestoWipe * 100).toInt()}%",
                    style = EditorialMonoStyle,
                    color = NexusDeepRed
                )
                Spacer(Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = manifestoScale
                            scaleY = manifestoScale
                        }
                ) {
                    Text(
                        text = manifestoSentence,
                        style = manifestoStyle,
                        color = NexusInk.copy(alpha = 0.34f)
                    )
                    Text(
                        text = manifestoSentence,
                        style = manifestoStyle,
                        color = NexusInk,
                        modifier = Modifier.drawWithContent {
                            val topEdge = size.height * (1f - manifestoWipe)
                            clipRect(top = topEdge, left = 0f, right = size.width, bottom = size.height) {
                                this@drawWithContent.drawContent()
                            }
                        }
                    )
                }

                Spacer(Modifier.height(22.dp))
                HorizontalDivider(thickness = 1.dp, color = HairlineInk16)
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Every protocol pairs approachable anime-inspired training with wholesome home-cooked diet plans and live Gemini coaching. Rest counts as progress.",
                    style = TextStyle(fontFamily = InterFontFamily, fontSize = 15.sp, lineHeight = 23.sp),
                    color = MutedInk56
                )
            }
        }

        // =================================================================
        // STAGE 3 — HORIZONTAL ANIME TEMPLATE RAIL ON CREAM
        // =================================================================
        item(key = KEY_STAGE_3_RAIL) {
            val railListState = rememberLazyListState()
            val railProgress by remember(reducedMotion, templates.size) {
                derivedStateOf {
                    if (reducedMotion || templates.isEmpty()) 1f
                    else ((railListState.firstVisibleItemIndex + 1).toFloat() / templates.size.toFloat())
                        .coerceIn(1f / templates.size.toFloat(), 1f)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NexusCream)
                    .padding(vertical = 36.dp)
            ) {
                HorizontalDivider(thickness = 1.dp, color = HairlineInk16)
                Spacer(Modifier.height(28.dp))

                Column(modifier = Modifier.padding(horizontal = 22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "03 // TRAINING CATALOGUE",
                            style = EditorialMonoStyle,
                            color = NexusInk
                        )
                        Text(
                            text = if (reducedMotion) "STATIC GRID" else "SWIPE RAIL →",
                            style = EditorialMonoStyle,
                            color = NexusHotRed
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    StaggeredWordHeading(
                        text = "ANIME PROTOCOL TEMPLATES",
                        style = TextStyle(
                            fontFamily = AntonFontFamily,
                            fontSize = 34.sp,
                            lineHeight = 32.sp,
                            letterSpacing = (-0.6).sp
                        ),
                        color = NexusInk,
                        reducedMotion = reducedMotion
                    )
                }

                Spacer(Modifier.height(20.dp))

                if (reducedMotion) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        templates.take(12).forEachIndexed { idx, tpl ->
                            EditorialTemplateRailCard(
                                template = tpl,
                                onClick = { onOpenTemplate(tpl.id) },
                                modifier = Modifier
                                    .width(164.dp)
                                    .testTag("landing_rail_card_$idx")
                            )
                        }
                    }
                } else {
                    LazyRow(
                        state = railListState,
                        contentPadding = PaddingValues(horizontal = 22.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        itemsIndexed(templates, key = { _, tpl -> tpl.id }) { idx, tpl ->
                            EditorialTemplateRailCard(
                                template = tpl,
                                onClick = { onOpenTemplate(tpl.id) },
                                modifier = Modifier
                                    .width(248.dp)
                                    .testTag("landing_rail_card_$idx")
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                Column(modifier = Modifier.padding(horizontal = 22.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(HairlineInk16)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(railProgress)
                                .fillMaxHeight()
                                .background(NexusHotRed)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "01 SUNG JIN-WOO • 02 TOJI FUSHIGURO • ${templates.size} ARCHETYPES",
                            style = EditorialMonoStyle,
                            color = MutedInk56
                        )
                        Text(
                            text = "${(railProgress * 100).toInt()}%",
                            style = EditorialMonoStyle,
                            color = NexusHotRed
                        )
                    }
                }
            }
        }

        // =================================================================
        // STAGE 4 — THE PRINTED ARTIFACT ON DARK LOAM (#241A12)
        // =================================================================
        item(key = KEY_STAGE_4_ARTIFACT) {
            val artifactProgress by remember(reducedMotion) {
                derivedStateOf {
                    listState.stageProgress(
                        targetKey = KEY_STAGE_4_ARTIFACT,
                        targetIndex = 3,
                        reducedMotion = reducedMotion,
                        reducedFallback = 1f
                    )
                }
            }
            val artifactPhaseIndex by remember(reducedMotion) {
                derivedStateOf {
                    if (reducedMotion) 3 else floor(artifactProgress * 4f).toInt().coerceIn(0, 3)
                }
            }
            val activeArtifactPhase = if (manualArtifactPhase in 0..3) manualArtifactPhase else artifactPhaseIndex

            val packetAlpha = if (reducedMotion) 1f else (0.45f + 0.55f * artifactProgress).coerceIn(0f, 1f)
            val packetEnterY = if (reducedMotion) 0f else with(density) { (38.dp * (1f - artifactProgress)).toPx() }
            val packetScale = if (reducedMotion) 1f else (0.78f + 0.22f * artifactProgress).coerceIn(0.78f, 1f)
            val packetCut = if (reducedMotion) 1f else ((artifactProgress - 0.65f) / 0.35f).coerceIn(0f, 1f)
            val packetMeter = if (reducedMotion) 1f else artifactProgress
            val packetCopyX = if (reducedMotion) 0f else (1f - artifactProgress) * -14f

            val printedLot = when (activeArtifactPhase) {
                0 -> "NX-01 // INITIALIZING"
                1 -> "NX-01 // SHADOW MONARCH"
                2 -> "NX-01 // MONARCH + FUEL"
                else -> "NX-01 // READY TO ROUTE"
            }
            val printedTestResult = if (activeArtifactPhase == 0) "PENDING" else "VERIFIED • TEEN-SAFE"
            val printedWindow = when (activeArtifactPhase) {
                0 -> "AWAITING CHECK-IN"
                1 -> "5 DAYS + 2 REST / WK"
                2 -> "MON–SUN + BALANCED DIET"
                else -> "ACTIVE IN PLANNER"
            }
            val liveStatusLine = when (activeArtifactPhase) {
                0 -> "PHASE 01 — STAMPING LOT NUMBER"
                1 -> "PHASE 02 — SAFETY & SCALING VERIFIED"
                2 -> "PHASE 03 — DIET & ROUTINE LINKED"
                else -> "PHASE 04 — PERFORATION OPENED"
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NexusDarkLoam)
                    .padding(horizontal = 22.dp, vertical = 48.dp)
            ) {
                Text(
                    text = "04 // THE PRINTED TRAINING PACKET",
                    style = EditorialMonoStyle,
                    color = NexusHotRed
                )
                Spacer(Modifier.height(8.dp))
                StaggeredWordHeading(
                    text = "FROM ARCHETYPE TO PRINTED ROUTINE",
                    style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontSize = 34.sp,
                        lineHeight = 32.sp,
                        letterSpacing = (-0.6).sp
                    ),
                    color = NexusOffWhite,
                    reducedMotion = reducedMotion
                )
                Spacer(Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(NexusCream.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(packetMeter)
                            .fillMaxHeight()
                            .background(NexusHotRed)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = liveStatusLine,
                    style = EditorialMonoStyle,
                    color = NexusCream.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(22.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = packetAlpha
                            translationY = packetEnterY
                            scaleX = packetScale
                            scaleY = packetScale
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(3f / 4f)
                            .testTag("landing_printed_artifact"),
                        shape = RectangleShape,
                        color = NexusOffWhite,
                        border = BorderStroke(1.5.dp, NexusInk)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("NEXUS TRAINING HOUSE", style = EditorialMonoStyle, color = MutedInk56)
                                        Text("PHASE 0${activeArtifactPhase + 1}/04", style = EditorialMonoStyle, color = NexusHotRed)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "SHADOW MONARCH & DIET PACKET",
                                        style = TextStyle(
                                            fontFamily = AntonFontFamily,
                                            fontSize = 28.sp,
                                            lineHeight = 26.sp,
                                            letterSpacing = (-0.5).sp
                                        ),
                                        color = NexusInk
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    HorizontalDivider(thickness = 1.dp, color = HairlineInk16)
                                }

                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(vertical = 12.dp)
                                ) {
                                    val rings = 8
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    for (i in 1..rings) {
                                        val r = (size.minDimension * 0.055f) * i
                                        drawCircle(
                                            color = if (i == 5) NexusHotRed else NexusInk.copy(alpha = 0.22f),
                                            radius = r,
                                            center = Offset(cx, cy),
                                            style = Stroke(width = if (i == 5) 2.2f else 1.2f)
                                        )
                                    }
                                    drawLine(NexusInk.copy(alpha = 0.25f), Offset(0f, cy), Offset(size.width, cy), 1.2f)
                                    drawLine(NexusInk.copy(alpha = 0.25f), Offset(cx, 0f), Offset(cx, size.height), 1.2f)
                                }

                                Column {
                                    HorizontalDivider(thickness = 1.dp, color = HairlineInk16)
                                    ArtifactPrintRow(label = "PROTOCOL LOT", value = printedLot)
                                    HorizontalDivider(thickness = 1.dp, color = HairlineInk08)
                                    ArtifactPrintRow(label = "SAFETY AUDIT", value = printedTestResult)
                                    HorizontalDivider(thickness = 1.dp, color = HairlineInk08)
                                    ArtifactPrintRow(label = "DIET & WINDOW", value = printedWindow)
                                }
                            }

                            val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f) }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(20.dp)
                                    .align(Alignment.Center)
                                    .graphicsLayer {
                                        translationY = -24f + packetCut * 44f
                                        alpha = 0.25f + packetCut * 0.75f
                                    }
                            ) {
                                drawLine(
                                    color = if (packetCut > 0.7f) NexusHotRed else NexusInk,
                                    start = Offset(0f, size.height / 2f),
                                    end = Offset(size.width, size.height / 2f),
                                    strokeWidth = 2.dp.toPx(),
                                    pathEffect = dashEffect
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                Column(
                    modifier = Modifier.graphicsLayer { translationX = packetCopyX },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cues.forEachIndexed { idx, (cueTitle, cueBody) ->
                        val lit = idx <= activeArtifactPhase
                        val active = idx == activeArtifactPhase
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { manualArtifactPhase = idx }
                                .testTag("landing_cue_$idx"),
                            shape = RectangleShape,
                            color = if (active) NexusInk else NexusInk.copy(alpha = if (lit) 0.65f else 0.30f),
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) NexusHotRed else NexusCream.copy(alpha = if (lit) 0.35f else 0.14f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = cueTitle,
                                    style = EditorialMonoStyle.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) NexusHotRed else NexusCream.copy(alpha = if (lit) 0.92f else 0.45f)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = cueBody,
                                    style = TextStyle(fontFamily = InterFontFamily, fontSize = 13.5.sp, lineHeight = 19.sp),
                                    color = NexusOffWhite.copy(alpha = if (lit) 0.9f else 0.42f)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onStartJourney,
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = NexusHotRed),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("ENTER APP", style = EditorialMonoStyle.copy(fontWeight = FontWeight.Bold), color = NexusOffWhite)
                    }
                    OutlinedButton(
                        onClick = onOpenDiet,
                        shape = RectangleShape,
                        border = BorderStroke(1.5.dp, NexusCream),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("DIET PLANS", style = EditorialMonoStyle, color = NexusCream)
                    }
                }
            }
        }

        // =================================================================
        // STAGE 5 — PARALLAX SEASON BAND ON CREAM (22 CONTOUR LINES)
        // =================================================================
        item(key = KEY_STAGE_5_SEASONS) {
            val seasonProgress by remember(reducedMotion) {
                derivedStateOf {
                    listState.stageProgress(
                        targetKey = KEY_STAGE_5_SEASONS,
                        targetIndex = 4,
                        reducedMotion = reducedMotion,
                        reducedFallback = 0.5f
                    )
                }
            }
            val scrollSeasonIndex by remember {
                derivedStateOf {
                    floor(seasonProgress * 3f).toInt().coerceIn(0, 2)
                }
            }
            val activeSeasonIndex = if (manualSeasonIndex in 0..2) manualSeasonIndex else scrollSeasonIndex
            val seasonParallaxY = if (reducedMotion) 0f else (-0.04f + 0.08f * seasonProgress)
            val seasonScale = if (reducedMotion) 1f else (1.10f - 0.045f * seasonProgress)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NexusCream)
                    .clipToBounds()
            ) {
                SeasonContourCanvas(
                    reducedMotion = reducedMotion,
                    seasonParallaxY = seasonParallaxY,
                    seasonScale = seasonScale,
                    modifier = Modifier.matchParentSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 48.dp)
                ) {
                    Text(
                        text = "05 // SEASON CHAPTERS",
                        style = EditorialMonoStyle,
                        color = NexusDeepRed
                    )
                    Spacer(Modifier.height(8.dp))
                    StaggeredWordHeading(
                        text = "THREE CHAPTERS OF CONSISTENCY",
                        style = TextStyle(
                            fontFamily = AntonFontFamily,
                            fontSize = 34.sp,
                            lineHeight = 32.sp,
                            letterSpacing = (-0.6).sp
                        ),
                        color = NexusInk,
                        reducedMotion = reducedMotion
                    )
                    Spacer(Modifier.height(22.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        seasonChapters.forEachIndexed { idx, (key, label, body) ->
                            val isActive = idx == activeSeasonIndex
                            val chapterAlpha = if (isActive) 1f else 0.3f
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer { alpha = chapterAlpha }
                                    .clickable { manualSeasonIndex = idx }
                                    .testTag("landing_chapter_$key"),
                                shape = RectangleShape,
                                color = NexusOffWhite,
                                border = BorderStroke(
                                    width = if (isActive) 1.5.dp else 1.dp,
                                    color = if (isActive) NexusHotRed else NexusInk
                                )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = label,
                                        style = EditorialMonoStyle.copy(fontWeight = FontWeight.Bold),
                                        color = if (isActive) NexusHotRed else NexusInk
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = body,
                                        style = TextStyle(fontFamily = InterFontFamily, fontSize = 12.sp, lineHeight = 17.sp),
                                        color = NexusInk
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    val activeChapterKey = seasonChapters[activeSeasonIndex].first
                    val activeChapterLabel = seasonChapters[activeSeasonIndex].second
                    Button(
                        onClick = { onOpenChapter(activeChapterKey) },
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = NexusInk),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            text = "ENTER $activeChapterLabel",
                            style = EditorialMonoStyle.copy(fontWeight = FontWeight.Bold),
                            color = NexusOffWhite
                        )
                    }
                }
            }
        }

        // =================================================================
        // POST-STAGE 1: RULED CATALOGUE & DIET INDEX TABLE HEADER
        // =================================================================
        item(key = KEY_STAGE_6_INDEX_HEADER) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NexusOffWhite)
                    .padding(start = 22.dp, end = 22.dp, top = 40.dp)
            ) {
                Text("06 // INDEX TABLE", style = EditorialMonoStyle, color = NexusDeepRed)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "TEMPLATES, DIET & APP ROUTING",
                    style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontSize = 30.sp,
                        lineHeight = 29.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = NexusInk
                )
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(thickness = 1.5.dp, color = NexusInk)
            }
        }

        // Lazily virtualized 69 template rows so cold start never composes off-screen rows
        items(items = templates, key = { "idx_${it.id}" }) { tpl ->
            val pairedDiet = remember(tpl.pairedDietId) { DietCatalog.byId(tpl.pairedDietId) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NexusOffWhite)
                    .padding(horizontal = 22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTemplate(tpl.id) }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${tpl.lotCode}  •  ${tpl.inspiration.uppercase()}",
                            style = EditorialMonoStyle,
                            color = MutedInk56
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tpl.name.uppercase(),
                            style = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                            color = NexusInk
                        )
                        Text(
                            text = "Diet: ${pairedDiet.name}",
                            style = TextStyle(fontFamily = InterFontFamily, fontSize = 12.5.sp),
                            color = MutedInk56
                        )
                    }
                    Text(
                        text = tpl.xpMark,
                        style = EditorialMonoStyle.copy(fontWeight = FontWeight.Bold),
                        color = NexusHotRed
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = HairlineInk16)
            }
        }

        // =================================================================
        // POST-STAGE 2: RULED FAQ DISCLOSURE ROWS
        // =================================================================
        item(key = KEY_STAGE_7_FAQS) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NexusOffWhite)
                    .padding(horizontal = 22.dp, vertical = 34.dp)
            ) {
                Text("07 // QUESTIONS", style = EditorialMonoStyle, color = NexusDeepRed)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "FREQUENTLY ASKED",
                    style = TextStyle(fontFamily = AntonFontFamily, fontSize = 30.sp, lineHeight = 29.sp),
                    color = NexusInk
                )
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(thickness = 1.5.dp, color = NexusInk)

                faqs.forEachIndexed { idx, (q, a) ->
                    val open = expandedFaq == idx
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedFaq = if (open) -1 else idx }
                            .padding(vertical = 14.dp)
                            .testTag("landing_faq_$idx")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = q,
                                style = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
                                color = NexusInk,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (open) "Collapse answer" else "Expand answer",
                                tint = if (open) NexusHotRed else NexusInk
                            )
                        }
                        AnimatedVisibility(visible = open) {
                            Text(
                                text = a,
                                style = TextStyle(fontFamily = InterFontFamily, fontSize = 14.sp, lineHeight = 21.sp),
                                color = MutedInk56,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = HairlineInk16)
                }
            }
        }

        // =================================================================
        // POST-STAGE 3: DARK LOAM EDITORIAL FOOTER
        // =================================================================
        item(key = KEY_STAGE_8_FOOTER) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NexusDarkLoam)
                    .padding(horizontal = 22.dp, vertical = 38.dp)
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = NexusOffWhite)) { append("NEXUS ") }
                        withStyle(SpanStyle(color = NexusHotRed)) { append("FITNESS AI") }
                    },
                    style = TextStyle(fontFamily = AntonFontFamily, fontSize = 32.sp, letterSpacing = (-0.5).sp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Editorial movement, anime training protocols, balanced daily diet plans, and smart AI coaching with automatic cloud sync.",
                    style = TextStyle(fontFamily = InterFontFamily, fontSize = 13.5.sp, lineHeight = 20.sp),
                    color = NexusCream.copy(alpha = 0.78f)
                )
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onStartJourney,
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = NexusHotRed),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = if (isSignedIn) "DASHBOARD" else "LAUNCH APP",
                            style = EditorialMonoStyle.copy(fontWeight = FontWeight.Bold),
                            color = NexusOffWhite
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenPrivacyHelp,
                        shape = RectangleShape,
                        border = BorderStroke(1.dp, NexusCream),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("PRIVACY & HELP", style = EditorialMonoStyle, color = NexusCream)
                    }
                }
                Spacer(Modifier.height(28.dp).navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun EditorialTemplateRailCard(
    template: AnimeWorkoutTemplate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RectangleShape,
        color = NexusOffWhite,
        border = BorderStroke(1.5.dp, NexusInk)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .background(NexusInk)
            ) {
                TemplateCoverArtwork(
                    template = template,
                    compact = false,
                    modifier = Modifier.fillMaxSize()
                )
            }
            HorizontalDivider(thickness = 1.5.dp, color = NexusInk)
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(template.lotCode, style = EditorialMonoStyle, color = MutedInk56)
                    Text(template.xpMark, style = EditorialMonoStyle.copy(fontWeight = FontWeight.Bold), color = NexusHotRed)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = template.name.uppercase(),
                    style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontSize = 22.sp,
                        lineHeight = 22.sp,
                        letterSpacing = (-0.4).sp
                    ),
                    color = NexusInk,
                    maxLines = 2
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = template.inspiration.uppercase(),
                    style = EditorialMonoStyle,
                    color = MutedInk56,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ArtifactPrintRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = EditorialMonoStyle, color = MutedInk56)
        Text(value, style = EditorialMonoStyle.copy(fontWeight = FontWeight.Bold), color = NexusHotRed)
    }
}

/**
 * Dedicated Sign-In / Sign-Up Gate Screen powered by Jetpack Credential Manager (Google Sign-In).
 */
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onBackToLanding: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val strings = LocalStrings.current

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusDarkLoam)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(68.dp),
                shape = RectangleShape,
                color = NexusInk,
                border = BorderStroke(1.5.dp, NexusHotRed)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.SelfImprovement,
                        contentDescription = "Nexus Fitness AI emblem",
                        tint = NexusHotRed,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "SIGN IN TO NEXUS",
                style = MaterialTheme.typography.displaySmall,
                color = NexusOffWhite
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Sign in with Google to keep your templates, diet habits, routines, weekly planner, XP rank, and companions synced across sessions.",
                style = MaterialTheme.typography.bodyMedium,
                color = NexusCream.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    val manager = credentialManager
                    if (manager == null) {
                        errorMessage = "Sign-in services are unavailable on this device right now. Please try again later."
                        return@Button
                    }
                    isLoading = true
                    errorMessage = null
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = manager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                            errorMessage = "Sign-in was dismissed. Tap the button whenever you're ready."
                        }
                    )
                },
                enabled = !isLoading,
                shape = RectangleShape,
                colors = ButtonDefaults.buttonColors(containerColor = NexusHotRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = NexusOffWhite,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(strings.signingIn, color = NexusOffWhite)
                } else {
                    Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, tint = NexusOffWhite)
                    Spacer(Modifier.width(10.dp))
                    Text(strings.signInWithGoogle, color = NexusOffWhite)
                }
            }

            if (errorMessage != null) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RectangleShape,
                    color = NexusDeepRed.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, NexusHotRed)
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = NexusOffWhite,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            OutlinedButton(
                onClick = onBackToLanding,
                shape = RectangleShape,
                border = BorderStroke(1.dp, NexusCream.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("back_to_landing_button")
            ) {
                Text("Back to Editorial Overview", color = NexusCream)
            }
        }
    }
}
