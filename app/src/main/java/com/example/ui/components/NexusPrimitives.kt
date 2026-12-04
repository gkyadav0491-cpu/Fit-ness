package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feedback.RpgFeedbackEvent
import com.example.feedback.RpgFeedbackManager
import com.example.ui.theme.NexusPalette
import com.example.ui.theme.NexusTheme

/**
 * Visual variants for [NexusButton] strictly adhering to the Nexus Fitness AI editorial palette
 * (Cream #E7E2D8, Ink #171717, Hot Red #EF493C, Deep Red #B92725, Off-White #FFFDF8, Dark Loam #241A12)
 * with zero border radius ([RectangleShape]) and zero decorative shadows.
 */
enum class NexusButtonVariant {
    /** Signature Hot Red (#EF493C) primary action mark with Off-White (#FFFDF8) label. */
    Primary,
    /** Dark Loam (#241A12) structural button with Cream (#E7E2D8) label and 1.5dp border. */
    Secondary,
    /** Transparent surface with strict 1.5dp solid border and zero elevation. */
    Outlined,
    /** Low-emphasis borderless text action with Material ripple feedback. */
    Ghost,
    /** Editorial Ink (#171717) block with Cream (#E7E2D8) text and 1.5dp Hot Red accent rule. */
    Editorial
}

enum class NexusButtonSize {
    Compact,
    Default,
    Large
}

/**
 * Reusable zero-radius themed button enforcing 48dp minimum accessibility touch targets,
 * zero shadow elevation, crisp 1.5dp editorial borders, Martian Mono/Inter typography,
 * loading state feedback, and optional leading/trailing icons.
 */
@Composable
fun NexusButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: NexusButtonVariant = NexusButtonVariant.Primary,
    size: NexusButtonSize = NexusButtonSize.Default,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fullWidth: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    shape: Shape = RectangleShape,
    testTag: String? = null,
    hapticEvent: RpgFeedbackEvent? = RpgFeedbackEvent.SUBTLE_TAP
) {
    val context = LocalContext.current
    val handleClick: () -> Unit = {
        hapticEvent?.let { RpgFeedbackManager.trigger(context, it) }
        onClick()
    }
    val minHeight = when (size) {
        NexusButtonSize.Compact -> 48.dp
        NexusButtonSize.Default -> 50.dp
        NexusButtonSize.Large -> 56.dp
    }
    val contentPadding = when (size) {
        NexusButtonSize.Compact -> PaddingValues(horizontal = 14.dp, vertical = 10.dp)
        NexusButtonSize.Default -> PaddingValues(horizontal = 20.dp, vertical = 12.dp)
        NexusButtonSize.Large -> PaddingValues(horizontal = 24.dp, vertical = 14.dp)
    }
    val labelStyle = when (size) {
        NexusButtonSize.Compact -> NexusTheme.typographyTokens.technicalLabel.copy(
            fontSize = 10.5.sp,
            letterSpacing = 1.9.sp,
            fontWeight = FontWeight.Medium
        )
        NexusButtonSize.Default -> MaterialTheme.typography.labelLarge.copy(
            letterSpacing = 1.6.sp,
            fontWeight = FontWeight.Bold
        )
        NexusButtonSize.Large -> MaterialTheme.typography.titleSmall.copy(
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Bold
        )
    }

    val zeroElevation = ButtonDefaults.buttonElevation(
        defaultElevation = 0.dp,
        pressedElevation = 0.dp,
        focusedElevation = 0.dp,
        hoveredElevation = 0.dp,
        disabledElevation = 0.dp
    )

    val baseModifier = modifier
        .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
        .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)

    val effectiveEnabled = enabled && !isLoading

    val buttonContent: @Composable (Color) -> Unit = { contentColor ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = contentColor
                )
                Spacer(Modifier.width(10.dp))
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
            }

            Text(
                text = text.uppercase(),
                style = labelStyle,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!isLoading && trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    when (variant) {
        NexusButtonVariant.Primary -> {
            val container = NexusPalette.HotRed
            val content = NexusPalette.OffWhite
            Button(
                onClick = handleClick,
                modifier = baseModifier,
                enabled = effectiveEnabled,
                shape = shape,
                elevation = zeroElevation,
                contentPadding = contentPadding,
                border = BorderStroke(1.5.dp, NexusPalette.DeepRed),
                colors = ButtonDefaults.buttonColors(
                    containerColor = container,
                    contentColor = content,
                    disabledContainerColor = container.copy(alpha = 0.38f),
                    disabledContentColor = content.copy(alpha = 0.65f)
                )
            ) {
                buttonContent(if (effectiveEnabled) content else content.copy(alpha = 0.65f))
            }
        }

        NexusButtonVariant.Secondary -> {
            val container = NexusPalette.DarkLoam
            val content = NexusPalette.Cream
            Button(
                onClick = handleClick,
                modifier = baseModifier,
                enabled = effectiveEnabled,
                shape = shape,
                elevation = zeroElevation,
                contentPadding = contentPadding,
                border = BorderStroke(1.5.dp, NexusPalette.Cream.copy(alpha = 0.32f)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = container,
                    contentColor = content,
                    disabledContainerColor = container.copy(alpha = 0.45f),
                    disabledContentColor = content.copy(alpha = 0.55f)
                )
            ) {
                buttonContent(if (effectiveEnabled) content else content.copy(alpha = 0.55f))
            }
        }

        NexusButtonVariant.Outlined -> {
            val content = MaterialTheme.colorScheme.onSurface
            OutlinedButton(
                onClick = handleClick,
                modifier = baseModifier,
                enabled = effectiveEnabled,
                shape = shape,
                contentPadding = contentPadding,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (effectiveEnabled) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    }
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = content,
                    disabledContentColor = content.copy(alpha = 0.45f)
                )
            ) {
                buttonContent(if (effectiveEnabled) content else content.copy(alpha = 0.45f))
            }
        }

        NexusButtonVariant.Ghost -> {
            val content = NexusPalette.HotRed
            TextButton(
                onClick = handleClick,
                modifier = baseModifier,
                enabled = effectiveEnabled,
                shape = shape,
                contentPadding = contentPadding,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = content,
                    disabledContentColor = content.copy(alpha = 0.45f)
                )
            ) {
                buttonContent(if (effectiveEnabled) content else content.copy(alpha = 0.45f))
            }
        }

        NexusButtonVariant.Editorial -> {
            val container = NexusPalette.Ink
            val content = NexusPalette.Cream
            Button(
                onClick = handleClick,
                modifier = baseModifier,
                enabled = effectiveEnabled,
                shape = shape,
                elevation = zeroElevation,
                contentPadding = contentPadding,
                border = BorderStroke(1.5.dp, NexusPalette.HotRed),
                colors = ButtonDefaults.buttonColors(
                    containerColor = container,
                    contentColor = content,
                    disabledContainerColor = container.copy(alpha = 0.45f),
                    disabledContentColor = content.copy(alpha = 0.55f)
                )
            ) {
                buttonContent(if (effectiveEnabled) content else content.copy(alpha = 0.55f))
            }
        }
    }
}

/**
 * Surface hierarchy variants for [NexusCard] enforcing zero border radius ([RectangleShape])
 * and zero decorative elevation shadows.
 */
enum class NexusCardVariant {
    /** Standard themed surface card with strict 1.5dp border and 0dp corner radius. */
    Default,
    /** Subtle hairline-bordered card for safety notices, rules, and metadata strips. */
    Tonal,
    /** Warm archival paper Off-White (#FFFDF8) sheet with 1.5dp solid Ink (#171717) border. */
    Paper,
    /** Dark Loam (#241A12) contrast editorial panel with Cream (#E7E2D8) ink. */
    Editorial,
    /** Futuristic anime HUD card with 1.5dp active mark border and crisp top accent strip. */
    Accent
}

/**
 * Reusable zero-radius card container enforcing flat print/HUD geometry (0dp radii, 0dp elevation),
 * strict 1.5dp borders on paper/editorial surfaces, 1dp hairlines on tonal strips, and optional
 * clickable ripple feedback.
 */
@Composable
fun NexusCard(
    modifier: Modifier = Modifier,
    variant: NexusCardVariant = NexusCardVariant.Default,
    accentColor: Color? = null,
    shape: Shape = RectangleShape,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val resolvedAccent = accentColor ?: NexusPalette.HotRed

    val containerColor = when (variant) {
        NexusCardVariant.Default -> MaterialTheme.colorScheme.surface
        NexusCardVariant.Tonal -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        NexusCardVariant.Paper -> NexusPalette.OffWhite
        NexusCardVariant.Editorial -> NexusPalette.DarkLoam
        NexusCardVariant.Accent -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = when (variant) {
        NexusCardVariant.Paper -> NexusPalette.Ink
        NexusCardVariant.Editorial -> NexusPalette.Cream
        else -> MaterialTheme.colorScheme.onSurface
    }
    val borderStroke = when (variant) {
        NexusCardVariant.Default -> BorderStroke(1.5.dp, NexusTheme.colors.cardBorder)
        NexusCardVariant.Tonal -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        NexusCardVariant.Paper -> BorderStroke(1.5.dp, NexusPalette.Ink)
        NexusCardVariant.Editorial -> BorderStroke(1.5.dp, NexusPalette.HotRed.copy(alpha = 0.65f))
        NexusCardVariant.Accent -> BorderStroke(1.5.dp, resolvedAccent)
    }

    val zeroElevation = CardDefaults.cardElevation(
        defaultElevation = 0.dp,
        pressedElevation = 0.dp,
        focusedElevation = 0.dp,
        hoveredElevation = 0.dp,
        draggedElevation = 0.dp,
        disabledElevation = 0.dp
    )

    val cardModifier = modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.defaultMinSize(minHeight = 48.dp) else Modifier)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)

    val cardBody: @Composable ColumnScope.() -> Unit = {
        if (variant == NexusCardVariant.Accent || accentColor != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(resolvedAccent)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = cardModifier,
            shape = shape,
            elevation = zeroElevation,
            colors = CardDefaults.cardColors(
                containerColor = containerColor,
                contentColor = contentColor
            ),
            border = borderStroke,
            content = cardBody
        )
    } else {
        Card(
            modifier = cardModifier,
            shape = shape,
            elevation = zeroElevation,
            colors = CardDefaults.cardColors(
                containerColor = containerColor,
                contentColor = contentColor
            ),
            border = borderStroke,
            content = cardBody
        )
    }
}

/**
 * Crisp 1dp hairline rule consistent with the warm-print editorial register.
 */
@Composable
fun NexusHairline(
    modifier: Modifier = Modifier,
    strong: Boolean = false,
    color: Color = if (strong) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    }
) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = if (strong) 1.5.dp else 1.dp,
        color = color
    )
}

/**
 * Semantic typography roles mapped strictly to Anton (display/headlines),
 * Inter (titles/body), and Martian Mono (technical labels/marks).
 */
enum class NexusTextRole {
    HeroDisplay,
    ManifestoDisplay,
    SectionHeading,
    CardTitle,
    BodyLarge,
    BodyMedium,
    BodySmall,
    TechnicalLabel,
    HudMetric,
    MonoBadge
}

/**
 * Semantic typography wrapper resolving a [NexusTextRole] against [NexusTheme.typographyTokens].
 */
@Composable
fun NexusTypographyText(
    text: String,
    modifier: Modifier = Modifier,
    role: NexusTextRole = NexusTextRole.BodyMedium,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val tokens = NexusTheme.typographyTokens
    val style: TextStyle = when (role) {
        NexusTextRole.HeroDisplay -> tokens.heroDisplay
        NexusTextRole.ManifestoDisplay -> tokens.manifestoDisplay
        NexusTextRole.SectionHeading -> tokens.sectionHeading
        NexusTextRole.CardTitle -> tokens.cardTitle
        NexusTextRole.BodyLarge -> MaterialTheme.typography.bodyLarge
        NexusTextRole.BodyMedium -> tokens.bodyReadable
        NexusTextRole.BodySmall -> MaterialTheme.typography.bodySmall
        NexusTextRole.TechnicalLabel -> tokens.technicalLabel.copy(fontSize = 10.5.sp, letterSpacing = 1.9.sp)
        NexusTextRole.HudMetric -> tokens.hudMetric
        NexusTextRole.MonoBadge -> tokens.monoBadge.copy(fontSize = 10.5.sp, letterSpacing = 1.8.sp)
    }
    Text(
        text = text,
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow
    )
}

/**
 * Ergonomic composable typography wrappers enforcing Anton display, Inter body,
 * and wide-tracked uppercase Martian Mono (10.5sp, +0.18em) zero-radius tags across the app.
 */
object NexusTypography {

    /** Expressive uppercase Anton hero or manifesto display line. */
    @Composable
    fun Display(
        text: String,
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.onBackground,
        manifesto: Boolean = false,
        textAlign: TextAlign? = null,
        maxLines: Int = Int.MAX_VALUE
    ) {
        NexusTypographyText(
            text = text.uppercase(),
            modifier = modifier,
            role = if (manifesto) NexusTextRole.ManifestoDisplay else NexusTextRole.HeroDisplay,
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }

    /** Condensed uppercase Anton section headline for editorial chapters and modules. */
    @Composable
    fun Headline(
        text: String,
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.onBackground,
        textAlign: TextAlign? = null,
        maxLines: Int = Int.MAX_VALUE
    ) {
        NexusTypographyText(
            text = text.uppercase(),
            modifier = modifier,
            role = NexusTextRole.SectionHeading,
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }

    /** Inter bold/semibold card or panel title. */
    @Composable
    fun Title(
        text: String,
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.onSurface,
        fontWeight: FontWeight = FontWeight.Bold,
        maxLines: Int = Int.MAX_VALUE
    ) {
        Text(
            text = text,
            modifier = modifier,
            style = NexusTheme.typographyTokens.cardTitle.copy(fontWeight = fontWeight),
            color = color,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }

    /** Readable Inter body copy (never red body copy — honors editorial red-rationing rule). */
    @Composable
    fun Body(
        text: String,
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        small: Boolean = false,
        textAlign: TextAlign? = null,
        maxLines: Int = Int.MAX_VALUE
    ) {
        NexusTypographyText(
            text = text,
            modifier = modifier,
            role = if (small) NexusTextRole.BodySmall else NexusTextRole.BodyMedium,
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }

    /** Wide-tracked Martian Mono technical eyebrow, lot code, or HUD metadata label. */
    @Composable
    fun MonoLabel(
        text: String,
        modifier: Modifier = Modifier,
        color: Color = NexusPalette.HotRed,
        uppercase: Boolean = true,
        maxLines: Int = 1
    ) {
        NexusTypographyText(
            text = if (uppercase) text.uppercase() else text,
            modifier = modifier,
            role = NexusTextRole.TechnicalLabel,
            color = color,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }

    /** Futuristic anime HUD numeric/stat readout pairing an Anton metric with a Martian Mono caption. */
    @Composable
    fun HudStat(
        value: String,
        label: String,
        modifier: Modifier = Modifier,
        valueColor: Color = MaterialTheme.colorScheme.onSurface,
        labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Column(modifier = modifier) {
            NexusTypographyText(
                text = value,
                role = NexusTextRole.HudMetric,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            MonoLabel(
                text = label,
                color = labelColor
            )
        }
    }

    /** Zero-radius Martian Mono status/category mark tag with 1dp crisp border. */
    @Composable
    fun MonoBadge(
        text: String,
        modifier: Modifier = Modifier,
        accentColor: Color = NexusPalette.HotRed
    ) {
        Surface(
            modifier = modifier,
            shape = RectangleShape,
            color = accentColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, accentColor)
        ) {
            NexusTypographyText(
                text = text.uppercase(),
                role = NexusTextRole.MonoBadge,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}
