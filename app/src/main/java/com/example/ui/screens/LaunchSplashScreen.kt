package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FitNessLightBg
import com.example.ui.theme.FitNessLightCard
import com.example.ui.theme.FitNessSlateInk
import com.example.ui.theme.FitNessSlateMuted
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSky
import com.example.ui.theme.NexusViolet
import kotlinx.coroutines.delay

/**
 * Stage 1 — Launch Splash Animation (`SPLASH`).
 * Renders a crisp Light Theme ~1.8s GPU-accelerated Fit Ness splash with the official brand logo,
 * glowing energy ring, and smooth spring scale/fade reveal before entering the Awakening Story.
 */
@Composable
fun LaunchSplashScreen(
    onSplashFinished: () -> Unit
) {
    var revealed by remember { mutableStateOf(false) }
    var fadingOut by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        revealed = true
        delay(1500L)
        fadingOut = true
        delay(280L)
        onSplashFinished()
    }

    val logoScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.72f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "splash_logo_scale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = when {
            fadingOut -> 0f
            revealed -> 1f
            else -> 0f
        },
        animationSpec = tween(durationMillis = if (fadingOut) 260 else 420, easing = FastOutSlowInEasing),
        label = "splash_content_alpha"
    )

    val infinite = rememberInfiniteTransition(label = "splash_energy_ring")
    val ringRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_ring_rot"
    )
    val ringPulse by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_ring_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        FitNessLightBg,
                        Color(0xFFEEF2FF),
                        FitNessLightBg
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("launch_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    alpha = contentAlpha
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center
            ) {
                // GPU-composited glowing rotating energy ring
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = ringRotation
                            scaleX = ringPulse
                            scaleY = ringPulse
                        }
                ) {
                    val radius = size.minDimension * 0.44f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NexusViolet.copy(alpha = 0.24f),
                                NexusSky.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.50f
                        ),
                        radius = size.minDimension * 0.50f,
                        center = center
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                NexusViolet,
                                NexusSky,
                                NexusHotRed,
                                NexusViolet
                            )
                        ),
                        startAngle = 0f,
                        sweepAngle = 290f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Surface(
                    modifier = Modifier
                        .size(108.dp)
                        .graphicsLayer {
                            scaleX = logoScale
                            scaleY = logoScale
                        }
                        .shadow(16.dp, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    color = FitNessLightCard,
                    border = BorderStroke(2.dp, NexusViolet.copy(alpha = 0.35f))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_fit_ness_brand_logo),
                        contentDescription = "Fit Ness app icon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(28.dp))
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Fit Ness",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = FitNessSlateInk,
                letterSpacing = (-0.5).sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Every legend starts at Level 1",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = FitNessSlateMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
