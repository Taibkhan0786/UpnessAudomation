package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiTaskState
import com.example.data.ContentItem
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.TagFlowRow
import com.example.ui.components.UpnessCard
import com.example.ui.components.shareText
import com.example.ui.theme.LocalBusinessPalette
import com.example.ui.theme.LocalBusinessPreset

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarketingScreen(
    contentItems: List<ContentItem>,
    prefillIdea: String,
    onConsumePrefill: () -> Unit,
    aiState: AiTaskState,
    onGenerate: (idea: String, count: Int) -> Unit,
    onStatusChange: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    val p = LocalBusinessPalette.current
    val preset = LocalBusinessPreset.current
    val context = LocalContext.current
    var idea by remember { mutableStateOf("") }
    var count by remember { mutableIntStateOf(1) }
    var toDelete by remember { mutableStateOf<ContentItem?>(null) }

    LaunchedEffect(prefillIdea) {
        if (prefillIdea.isNotBlank()) {
            idea = prefillIdea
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
                Text(preset.marketingLabel, style = MaterialTheme.typography.headlineMedium.copy(color = p.ink))
                Text(
                    "Generate filmable Reels & Shorts scripts with hooks, scenes, voiceover & hashtags.",
                    style = MaterialTheme.typography.bodySmall.copy(color = p.mute)
                )
            }
        }

        // Generator Card
        item {
            UpnessCard {
                Text("AI Script Generator", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                OutlinedTextField(
                    value = idea,
                    onValueChange = { idea = it },
                    label = { Text("Topic or video idea (optional)") },
                    placeholder = { Text(preset.ideas.firstOrNull() ?: "Behind the scenes") },
                    modifier = Modifier.fillMaxWidth().testTag("script_idea_input")
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    preset.ideas.forEach { chip ->
                        FilterChip(selected = idea == chip, onClick = { idea = chip }, label = { Text(chip) })
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Scripts:", style = MaterialTheme.typography.labelMedium.copy(color = p.mute))
                    listOf(1, 2, 3).forEach { n ->
                        FilterChip(selected = count == n, onClick = { count = n }, label = { Text("$n") })
                    }
                }
                Button(
                    onClick = { onGenerate(idea, count) },
                    enabled = aiState !is AiTaskState.Working,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("generate_script_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Generate $count Script(s)", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (contentItems.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.MovieCreation,
                    title = "No scripts yet",
                    subtitle = "Tap an idea chip above and generate your first Reel script with AI."
                )
            }
        } else {
            items(contentItems.sortedByDescending { it.createdAt?.seconds ?: 0L }, key = { it.id }) { item ->
                ScriptCard(
                    item = item,
                    onStatusChange = { onStatusChange(item.id, it) },
                    onShare = {
                        val txt = buildString {
                            appendLine(item.title)
                            appendLine("Platform: ${item.platform} (${item.durationSec}s)")
                            if (item.hook.isNotBlank()) appendLine("\nHook: ${item.hook}")
                            if (item.scenesText.isNotEmpty()) {
                                appendLine("\nScenes:")
                                item.scenesText.forEachIndexed { idx, s -> appendLine("${idx + 1}. $s") }
                            }
                            if (item.cta.isNotBlank()) appendLine("\nCTA: ${item.cta}")
                            if (item.postCaption.isNotBlank()) appendLine("\nCaption: ${item.postCaption}")
                            if (item.hashtags.isNotEmpty()) appendLine("\n${item.hashtags.joinToString(" ")}")
                        }
                        shareText(context, txt, "Share script")
                    },
                    onDelete = { toDelete = item }
                )
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    toDelete?.let { item ->
        DeleteConfirmDialog(
            title = "Delete script?",
            body = "Remove \"${item.title}\"?",
            onConfirm = { onDelete(item.id); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
private fun ScriptCard(
    item: ContentItem,
    onStatusChange: (String) -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val p = LocalBusinessPalette.current
    var expanded by remember { mutableStateOf(false) }

    UpnessCard {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium.copy(color = p.ink, fontWeight = FontWeight.Bold))
                Text("${item.platform} • ${item.durationSec}s • ${item.scenesText.size} scenes", style = MaterialTheme.typography.bodySmall.copy(color = p.mute))
            }
            StatusPill(
                item.status.replaceFirstChar { it.uppercase() },
                when (item.status) { "posted" -> "ok"; "scheduled", "ready" -> "accent"; else -> "neutral" }
            )
            Icon(
                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = p.mute
            )
        }

        if (item.hook.isNotBlank()) {
            Surface(shape = RoundedCornerShape(10.dp), color = p.tint, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Hook: \"${item.hook}\"",
                    style = MaterialTheme.typography.bodySmall.copy(color = p.accent, fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item.scenesText.forEachIndexed { idx, scene ->
                    val parts = scene.split("|").map { it.trim() }
                    Surface(shape = RoundedCornerShape(10.dp), color = p.soft, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Scene ${idx + 1}", style = MaterialTheme.typography.labelSmall.copy(color = p.accent, fontWeight = FontWeight.Bold))
                            if (parts.size >= 2) {
                                Text("Visual: ${parts[0]}", style = MaterialTheme.typography.bodySmall.copy(color = p.ink))
                                Text("Voiceover: ${parts[1]}", style = MaterialTheme.typography.bodySmall.copy(color = p.ink, fontWeight = FontWeight.Medium))
                                if (parts.size >= 3) {
                                    Text("Caption: ${parts[2]}", style = MaterialTheme.typography.labelSmall.copy(color = p.mute))
                                }
                            } else {
                                Text(scene, style = MaterialTheme.typography.bodySmall.copy(color = p.ink))
                            }
                        }
                    }
                }
                if (item.cta.isNotBlank()) Text("CTA: ${item.cta}", style = MaterialTheme.typography.bodySmall.copy(color = p.ink, fontWeight = FontWeight.SemiBold))
                if (item.postCaption.isNotBlank()) Text("Caption: ${item.postCaption}", style = MaterialTheme.typography.bodySmall.copy(color = p.mute))
                if (item.hashtags.isNotEmpty()) TagFlowRow(item.hashtags, tone = "tint")
            }
        }

        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("draft", "ready", "scheduled", "posted").forEach { st ->
                FilterChip(selected = item.status == st, onClick = { onStatusChange(st) }, label = { Text(st.replaceFirstChar { it.uppercase() }) })
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f).height(48.dp)) {
                Icon(Icons.Default.Share, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share Script")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = p.mute)
            }
        }
    }
}
