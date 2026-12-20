package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiTaskState
import com.example.data.ResearchReport
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TagFlowRow
import com.example.ui.components.UpnessCard
import com.example.ui.theme.LocalBusinessPalette

@Composable
fun ResearchScreen(
    reports: List<ResearchReport>,
    prefillTopic: String,
    onConsumePrefill: () -> Unit,
    aiState: AiTaskState,
    onRunResearch: (String) -> Unit,
    onUseIdeaForReel: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val p = LocalBusinessPalette.current
    var topic by remember { mutableStateOf("") }

    LaunchedEffect(prefillTopic) {
        if (prefillTopic.isNotBlank()) {
            topic = prefillTopic
            onConsumePrefill()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Market Research", style = MaterialTheme.typography.headlineMedium.copy(color = p.ink))
                Text(
                    "Discover trending ideas, search keywords, best posting times & offers.",
                    style = MaterialTheme.typography.bodySmall.copy(color = p.mute)
                )
            }
        }
        item {
            UpnessCard {
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Focus topic (optional)") },
                    placeholder = { Text("e.g. Festive offers, bridal reels, weekend combos") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onRunResearch(topic) },
                    enabled = aiState !is AiTaskState.Working,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Run AI Research", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (reports.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Explore,
                    title = "No research reports yet",
                    subtitle = "Tap Run AI Research to uncover local trends and Reel hooks."
                )
            }
        } else {
            items(reports.sortedByDescending { it.createdAt?.seconds ?: 0L }, key = { it.id }) { r ->
                UpnessCard {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(r.topic, style = MaterialTheme.typography.titleMedium.copy(color = p.ink, fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDelete(r.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = p.mute)
                        }
                    }

                    if (r.trendsText.isNotEmpty()) {
                        Text("Trends", style = MaterialTheme.typography.labelMedium.copy(color = p.accent, fontWeight = FontWeight.SemiBold))
                        r.trendsText.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall.copy(color = p.ink)) }
                    }

                    if (r.ideasText.isNotEmpty()) {
                        HorizontalDivider(color = p.line)
                        Text("Content ideas (tap to turn into Reel)", style = MaterialTheme.typography.labelMedium.copy(color = p.accent, fontWeight = FontWeight.SemiBold))
                        r.ideasText.forEach { idea ->
                            Surface(shape = RoundedCornerShape(10.dp), color = p.soft, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(idea, style = MaterialTheme.typography.bodySmall.copy(color = p.ink), modifier = Modifier.weight(1f))
                                    TextButton(onClick = { onUseIdeaForReel(idea) }) {
                                        Icon(Icons.Default.MovieCreation, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Script")
                                    }
                                }
                            }
                        }
                    }

                    if (r.keywords.isNotEmpty()) {
                        Text("Search keywords", style = MaterialTheme.typography.labelMedium.copy(color = p.mute))
                        TagFlowRow(r.keywords, tone = "tint")
                    }
                    if (r.offers.isNotEmpty()) {
                        Text("Offer ideas", style = MaterialTheme.typography.labelMedium.copy(color = p.mute))
                        r.offers.forEach { Text("🎁 $it", style = MaterialTheme.typography.bodySmall.copy(color = p.ink)) }
                    }
                    if (r.bestTimes.isNotEmpty()) {
                        Text("Best times: ${r.bestTimes.joinToString(" • ")}", style = MaterialTheme.typography.labelSmall.copy(color = p.mute))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
