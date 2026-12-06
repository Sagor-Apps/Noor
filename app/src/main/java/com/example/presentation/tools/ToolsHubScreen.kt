package com.example.presentation.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.NoorThemeTokens

private data class ToolEntry(
    val id: String,
    val titleRes: Int,
    val descRes: Int,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

@Composable
fun ToolsHubScreen(
    modifier: Modifier = Modifier,
    onOpenPrayerSchedule: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenZakat: () -> Unit,
    onOpenMirath: () -> Unit,
    onOpenFitrah: () -> Unit,
    onOpenDuas: () -> Unit,
    onOpenTracker: () -> Unit,
    onOpenMemorizer: () -> Unit = {},
) {
    val ext = NoorThemeTokens.colors
    val tools = listOf(
        ToolEntry("prayer_times", R.string.tool_prayer_times, R.string.tool_prayer_times_desc, Icons.Rounded.AccessTime, onOpenPrayerSchedule),
        ToolEntry("memorizer", R.string.tool_memorizer, R.string.tool_memorizer_desc, Icons.Rounded.AutoAwesome, onOpenMemorizer),
        ToolEntry("qibla", R.string.tool_qibla, R.string.tool_qibla_desc, Icons.Rounded.Explore, onOpenQibla),
        ToolEntry("tasbih", R.string.tool_tasbih, R.string.tool_tasbih_desc, Icons.Rounded.TouchApp, onOpenTasbih),
        ToolEntry("duas", R.string.tool_duas, R.string.tool_duas_desc, Icons.Rounded.Favorite, onOpenDuas),
        ToolEntry("zakat", R.string.tool_zakat, R.string.tool_zakat_desc, Icons.Rounded.AccountBalanceWallet, onOpenZakat),
        ToolEntry("mirath", R.string.tool_mirath, R.string.tool_mirath_desc, Icons.Rounded.AccountBalance, onOpenMirath),
        ToolEntry("fitrah", R.string.tool_fitrah, R.string.tool_fitrah_desc, Icons.Rounded.VolunteerActivism, onOpenFitrah),
        ToolEntry("tracker", R.string.tool_tracker, R.string.tool_tracker_desc, Icons.Rounded.CheckCircle, onOpenTracker),
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("tools_grid"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(R.string.tools_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ext.textPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }

            items(tools, key = { it.id }) { tool ->
                val title = stringResource(tool.titleRes)
                GlassCard(
                    cornerRadius = 22.dp,
                    onClick = tool.onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tool_card_${tool.id}"),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = ext.goldContainer,
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = tool.icon,
                                    contentDescription = title,
                                    tint = ext.goldAccent,
                                )
                            }
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.textPrimary,
                        )
                        Text(
                            text = stringResource(tool.descRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary,
                            minLines = 2,
                        )
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
