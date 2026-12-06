package com.example.presentation.tools

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GoldBadge
import com.example.core.designsystem.NoorThemeTokens
import com.example.domain.model.AppLanguage
import com.example.util.DigitFormatter
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(
    onBack: () -> Unit,
    viewModel: QiblaViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val isBn = state.settings.language == AppLanguage.BANGLA
    val useBnDigits = state.settings.useBanglaDigits
    val view = LocalView.current

    val relativeAngle = ((state.qiblaBearingDegrees.toFloat() - state.azimuthDegrees + 540f) % 360f) - 180f
    val isAligned = state.hasSensor && abs(relativeAngle) <= 5f

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        }
        wasAligned = isAligned
    }

    val animatedDialRotation by animateFloatAsState(
        targetValue = -state.azimuthDegrees,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dial_rotation",
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.qibla_title), color = ext.textPrimary) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("qibla_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.close_action), tint = ext.textPrimary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (!state.hasSensor) {
                    GlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = ext.dangerTint)
                            Spacer(modifier = Modifier.padding(6.dp))
                            Text(
                                text = stringResource(R.string.qibla_sensor_missing),
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.textPrimary,
                            )
                        }
                    }
                } else if (state.lowAccuracy) {
                    GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.qibla_low_accuracy),
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.goldAccent,
                        )
                    }
                }

                // Compass Dial
                GlassCard(
                    cornerRadius = 32.dp,
                    highlighted = isAligned,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                ) {
                    val primaryRing = if (isAligned) ext.successTint else ext.goldAccent
                    val tickColor = ext.textSecondary.copy(alpha = 0.5f)
                    val qiblaColor = ext.goldAccent

                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = size.minDimension / 2f

                            drawCircle(
                                color = primaryRing.copy(alpha = 0.35f),
                                radius = radius,
                                center = center,
                                style = Stroke(width = 3.dp.toPx()),
                            )

                            rotate(degrees = animatedDialRotation, pivot = center) {
                                // Degree ticks
                                for (deg in 0 until 360 step 15) {
                                    rotate(degrees = deg.toFloat(), pivot = center) {
                                        val isCardinal = deg % 90 == 0
                                        val len = if (isCardinal) 16.dp.toPx() else 8.dp.toPx()
                                        drawLine(
                                            color = if (deg == 0) Color(0xFFE05A47) else tickColor,
                                            start = Offset(center.x, center.y - radius + 6.dp.toPx()),
                                            end = Offset(center.x, center.y - radius + 6.dp.toPx() + len),
                                            strokeWidth = if (isCardinal) 3.dp.toPx() else 1.5.dp.toPx(),
                                        )
                                    }
                                }

                                // Qibla pointer needle rotated to qiblaBearingDegrees
                                rotate(degrees = state.qiblaBearingDegrees.toFloat(), pivot = center) {
                                    val needle = Path().apply {
                                        moveTo(center.x, center.y - radius + 24.dp.toPx())
                                        lineTo(center.x - 14.dp.toPx(), center.y + 10.dp.toPx())
                                        lineTo(center.x, center.y)
                                        lineTo(center.x + 14.dp.toPx(), center.y + 10.dp.toPx())
                                        close()
                                    }
                                    drawPath(needle, color = if (isAligned) ext.successTint else qiblaColor)

                                    // Kaaba cube symbol near tip
                                    drawRect(
                                        color = Color(0xFF141414),
                                        topLeft = Offset(center.x - 9.dp.toPx(), center.y - radius + 2.dp.toPx()),
                                        size = androidx.compose.ui.geometry.Size(18.dp.toPx(), 18.dp.toPx()),
                                    )
                                    drawLine(
                                        color = qiblaColor,
                                        start = Offset(center.x - 9.dp.toPx(), center.y - radius + 7.dp.toPx()),
                                        end = Offset(center.x + 9.dp.toPx(), center.y - radius + 7.dp.toPx()),
                                        strokeWidth = 2.dp.toPx(),
                                    )
                                }
                            }

                            // Center hub
                            drawCircle(color = primaryRing, radius = 7.dp.toPx(), center = center)
                        }

                        if (state.hasSensor) {
                            val hintText = when {
                                isAligned -> stringResource(R.string.qibla_aligned)
                                relativeAngle > 0f -> stringResource(R.string.qibla_turn_right)
                                else -> stringResource(R.string.qibla_turn_left)
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 8.dp),
                            ) {
                                GoldBadge(text = hintText)
                            }
                        }
                    }
                }

                // Bearing & Distance Card
                GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(stringResource(R.string.qibla_bearing_label), style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                            Text(
                                text = "${DigitFormatter.formatDecimal(state.qiblaBearingDegrees, 1, useBnDigits)}°",
                                style = MaterialTheme.typography.headlineSmall,
                                color = ext.goldAccent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(stringResource(R.string.kaaba_distance_label), style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                            Text(
                                text = "${DigitFormatter.formatDecimal(state.distanceKm, 0, useBnDigits)} ${stringResource(R.string.km_unit)}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = ext.textPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Location & Calibration Hint
                GlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isBn) state.settings.cachedLocationNameBn else state.settings.cachedLocationNameEn,
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.textPrimary,
                        )
                        Text(
                            text = stringResource(R.string.qibla_calibration_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary,
                            textAlign = TextAlign.Start,
                        )
                    }
                }
            }
        }
    }
}
