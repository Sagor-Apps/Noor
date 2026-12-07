package com.example.core.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed atmospheric gradient with a subtle cached Islamic geometric 8-pointed star lattice.
 */
@Composable
fun IslamicPatternBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val ext = NoorThemeTokens.colors
    val bgBrush = remember(ext) {
        Brush.verticalGradient(
            colors = listOf(ext.bgGradientTop, ext.bgGradientBottom),
        )
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush),
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val cellSize = 72.dp.toPx()
                    val cols = (size.width / cellSize).toInt() + 2
                    val rows = (size.height / cellSize).toInt() + 2
                    val stroke = Stroke(width = 1.dp.toPx())
                    val radius = cellSize * 0.34f
                    val combinedPath = Path()

                    // Precompute unit offsets for rotated and axis-aligned squares once
                    val diagCos = FloatArray(4) { i -> cos(Math.toRadians((i * 90 + 45).toDouble())).toFloat() * radius }
                    val diagSin = FloatArray(4) { i -> sin(Math.toRadians((i * 90 + 45).toDouble())).toFloat() * radius }
                    val axisCos = FloatArray(4) { i -> cos(Math.toRadians((i * 90).toDouble())).toFloat() * radius }
                    val axisSin = FloatArray(4) { i -> sin(Math.toRadians((i * 90).toDouble())).toFloat() * radius }

                    for (r in 0..rows) {
                        val xOffset = if (r % 2 == 1) cellSize * 0.5f else 0f
                        val cy = r * cellSize
                        for (c in 0..cols) {
                            val cx = c * cellSize + xOffset
                            combinedPath.moveTo(cx + diagCos[0], cy + diagSin[0])
                            for (i in 1..3) combinedPath.lineTo(cx + diagCos[i], cy + diagSin[i])
                            combinedPath.close()

                            combinedPath.moveTo(cx + axisCos[0], cy + axisSin[0])
                            for (i in 1..3) combinedPath.lineTo(cx + axisCos[i], cy + axisSin[i])
                            combinedPath.close()
                        }
                    }

                    onDrawBehind {
                        drawPath(combinedPath, color = ext.patternTint, style = stroke)
                    }
                },
        )
        content()
    }
}

/**
 * Modern glassmorphism card with layered translucent gradient, thin light/gold border,
 * soft shadow, and seamless API < 31 compatibility.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    highlighted: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val ext = NoorThemeTokens.colors
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(stiffness = 600f),
        label = "glass_press_scale",
    )

    val fillBrush = remember(ext, highlighted) {
        if (highlighted) {
            Brush.linearGradient(
                colors = if (ext.isDark) {
                    listOf(ext.tileContainer, ext.glassFillBottom)
                } else {
                    listOf(Color(0xFFFFFFFF), Color(0xFFEAF2FB))
                },
                start = Offset.Zero,
                end = Offset(800f, 800f),
            )
        } else {
            Brush.linearGradient(
                colors = listOf(ext.glassFillTop, ext.glassFillBottom),
                start = Offset.Zero,
                end = Offset(800f, 800f),
            )
        }
    }

    val borderBrush = remember(ext, highlighted) {
        val base = if (highlighted) ext.glassHighlightBorder else ext.glassBorder
        Brush.linearGradient(
            colors = listOf(
                base.copy(alpha = (base.alpha * 1.4f).coerceAtMost(0.95f)),
                base.copy(alpha = (base.alpha * 0.45f).coerceAtLeast(0.15f)),
            ),
        )
    }

    val clickableMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (highlighted) 10.dp else 4.dp,
                shape = shape,
                ambientColor = EmeraldDeep.copy(alpha = 0.25f),
                spotColor = EmeraldDeep.copy(alpha = 0.25f),
            )
            .clip(shape)
            .background(fillBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(clickableMod)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun GoldBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = ext.goldContainer,
        border = BorderStroke(0.75.dp, ext.goldAccent.copy(alpha = 0.45f)),
    ) {
        Text(
            text = text,
            color = ext.onGoldContainer,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val ext = NoorThemeTokens.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = ext.textPrimary,
            fontWeight = FontWeight.Bold,
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = ext.goldAccent,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
fun PermissionRationaleCard(
    icon: ImageVector,
    title: String,
    rationale: String,
    allowLabel: String,
    secondaryLabel: String? = null,
    onAllow: () -> Unit,
    onSecondary: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val ext = NoorThemeTokens.colors
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        highlighted = true,
        cornerRadius = 22.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = ext.goldContainer,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = ext.goldAccent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.textPrimary,
                )
            }
            Text(
                text = rationale,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.textSecondary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onAllow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(allowLabel)
                }
                if (secondaryLabel != null && onSecondary != null) {
                    OutlinedButton(
                        onClick = onSecondary,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(secondaryLabel)
                    }
                }
            }
        }
    }
}

/**
 * Smooth, gradient-filled animated progress bar with pill track, luminous sheen, and optional label/percentage row.
 */
@Composable
fun NoorAnimatedProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    startColor: Color? = null,
    endColor: Color? = null,
    trackColor: Color? = null,
    label: String? = null,
    trailingText: String? = null,
) {
    val ext = NoorThemeTokens.colors
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.85f,
            stiffness = androidx.compose.animation.core.Spring.StiffnessLow,
        ),
        label = "noor_progress_bar",
    )
    val activeStart = startColor ?: ext.accentBlue
    val activeEnd = endColor ?: ext.trackerGreen
    val resolvedTrack = trackColor ?: ext.dividerColor.copy(alpha = 0.55f)
    val fillBrush = remember(activeStart, activeEnd) {
        Brush.horizontalGradient(colors = listOf(activeStart, activeEnd))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (label != null || trailingText != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (label != null) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.textSecondary,
                    )
                }
                if (trailingText != null) {
                    Text(
                        text = trailingText,
                        style = MaterialTheme.typography.labelMedium,
                        color = activeEnd,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(CircleShape)
                .background(resolvedTrack),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (animatedProgress > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(height)
                        .clip(CircleShape)
                        .background(fillBrush),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((height * 0.42f).coerceAtLeast(1.5.dp))
                            .align(Alignment.TopStart)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.08f),
                                        Color.White.copy(alpha = 0.34f),
                                        Color.White.copy(alpha = 0.14f),
                                    ),
                                ),
                            ),
                    )
                }
            }
        }
    }
}

/**
 * Smooth animated circular progress ring with rounded caps and optional gradient sweep.
 */
@Composable
fun NoorCircularProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 5.5.dp,
    startColor: Color? = null,
    endColor: Color? = null,
    trackColor: Color? = null,
    centerContent: @Composable BoxScope.() -> Unit = {},
) {
    val ext = NoorThemeTokens.colors
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.85f,
            stiffness = androidx.compose.animation.core.Spring.StiffnessLow,
        ),
        label = "noor_circular_ring",
    )
    val resolvedStart = startColor ?: ext.accentBlue
    val resolvedEnd = endColor ?: ext.trackerGreen
    val resolvedTrack = trackColor ?: ext.dividerColor.copy(alpha = 0.65f)
    val sweepBrush = remember(resolvedStart, resolvedEnd) {
        Brush.sweepGradient(
            colors = listOf(resolvedStart, resolvedEnd, resolvedStart),
        )
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = androidx.compose.ui.geometry.Size(
                this.size.width - strokePx,
                this.size.height - strokePx,
            )
            val topLeft = Offset(inset, inset)

            drawArc(
                color = resolvedTrack,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = androidx.compose.ui.graphics.StrokeCap.Round),
            )

            val activeSweep = 360f * animatedProgress
            if (activeSweep > 0.5f) {
                drawArc(
                    brush = sweepBrush,
                    startAngle = -90f,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = androidx.compose.ui.graphics.StrokeCap.Round),
                )
            }
        }
        centerContent()
    }
}
