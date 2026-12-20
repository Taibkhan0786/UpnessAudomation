package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiTaskState
import com.example.data.AudienceSnapshot
import com.example.data.Business
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatTile
import com.example.ui.components.UpnessCard
import com.example.ui.theme.LocalBusinessPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AudienceScreen(
    business: Business,
    snapshots: List<AudienceSnapshot>,
    aiState: AiTaskState,
    onLogFollowers: (platform: String, count: Long) -> Unit,
    onGenerateGrowthPlan: () -> Unit
) {
    val p = LocalBusinessPalette.current
    var platform by remember { mutableStateOf("instagram") }
    var countText by remember { mutableStateOf("") }
    val platforms = listOf("instagram", "facebook", "youtube", "whatsapp", "google")
    val ordered = remember(snapshots) { snapshots.sortedBy { it.createdAt?.seconds ?: 0L }.takeLast(12) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Audience & Growth", style = MaterialTheme.typography.headlineMedium.copy(color = p.ink))
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile("Instagram", business.instagramFollowers.toString(), Icons.Default.TrendingUp, Modifier.weight(1f))
                StatTile("Facebook", business.facebookFollowers.toString(), Icons.Default.TrendingUp, Modifier.weight(1f))
            }
        }
        item {
            UpnessCard {
                Text("Log follower count", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    platforms.forEach { pl ->
                        FilterChip(selected = platform == pl, onClick = { platform = pl }, label = { Text(pl.replaceFirstChar { it.uppercase() }) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = countText,
                        onValueChange = { countText = it.filter { c -> c.isDigit() } },
                        label = { Text("Followers") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val v = countText.toLongOrNull() ?: return@Button
                            onLogFollowers(platform, v)
                            countText = ""
                        },
                        enabled = countText.isNotBlank(),
                        modifier = Modifier.height(56.dp)
                    ) { Text("Log") }
                }
            }
        }

        if (ordered.isNotEmpty()) {
            item {
                UpnessCard {
                    Text("Follower trend (${ordered.size} logs)", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                    val barColor = p.accent
                    val trackColor = p.soft
                    Canvas(modifier = Modifier.fillMaxWidth().height(130.dp).padding(vertical = 8.dp)) {
                        val maxVal = ordered.maxOf { it.followers }.coerceAtLeast(1L).toFloat()
                        val gap = 10f
                        val barW = ((size.width - gap * (ordered.size - 1)) / ordered.size).coerceAtLeast(10f)
                        ordered.forEachIndexed { idx, snap ->
                            val x = idx * (barW + gap)
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset(x, 0f),
                                size = Size(barW, size.height),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                            val h = (snap.followers / maxVal) * size.height
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(x, size.height - h),
                                size = Size(barW, h.coerceAtLeast(8f)),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                }
            }
        } else {
            item {
                EmptyStateCard(
                    icon = Icons.Default.TrendingUp,
                    title = "Track your growth",
                    subtitle = "Log Instagram or Facebook followers to visualize progress."
                )
            }
        }

        item {
            UpnessCard {
                Text("7-Day AI Growth Plan", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                if (business.growthGoal.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(10.dp), color = p.tint, modifier = Modifier.fillMaxWidth()) {
                        Text(business.growthGoal, style = MaterialTheme.typography.bodyMedium.copy(color = p.accent, fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(12.dp))
                    }
                }
                if (business.growthReviewPlan.isNotBlank()) {
                    Text("Google Review plan: ${business.growthReviewPlan}", style = MaterialTheme.typography.bodySmall.copy(color = p.ink))
                }
                if (business.growthRules.isNotEmpty()) {
                    HorizontalDivider(color = p.line)
                    business.growthRules.forEach { rule ->
                        Text("• $rule", style = MaterialTheme.typography.bodySmall.copy(color = p.ink))
                    }
                }
                Button(
                    onClick = onGenerateGrowthPlan,
                    enabled = aiState !is AiTaskState.Working,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (business.growthGoal.isBlank()) "Create 7-Day Growth Plan" else "Refresh Growth Plan")
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
