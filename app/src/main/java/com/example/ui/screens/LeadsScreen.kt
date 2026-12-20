package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiTaskState
import com.example.data.Lead
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ScoreBadge
import com.example.ui.components.UpnessCard
import com.example.ui.components.dialPhone
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.LocalBusinessPalette
import com.example.ui.theme.LocalBusinessPreset

@Composable
fun LeadsScreen(
    leads: List<Lead>,
    aiState: AiTaskState,
    onAdd: (name: String, phone: String, email: String, source: String, notes: String) -> Unit,
    onStatusChange: (leadId: String, status: String) -> Unit,
    onScoreAi: (Lead) -> Unit,
    onDelete: (String) -> Unit
) {
    val p = LocalBusinessPalette.current
    val preset = LocalBusinessPreset.current
    val context = LocalContext.current
    var showAdd by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("all") }
    var toDelete by remember { mutableStateOf<Lead?>(null) }

    val statuses = listOf("all", "new", "contacted", "qualified", "won", "lost")
    val filtered = remember(leads, filter) {
        val sorted = leads.sortedByDescending { it.createdAt?.seconds ?: 0L }
        if (filter == "all") sorted else sorted.filter { it.status == filter }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = p.accent,
                contentColor = p.onAccent,
                modifier = Modifier.testTag("add_lead_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add ${preset.leadSingular}")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(preset.leadsLabel, style = MaterialTheme.typography.headlineMedium.copy(color = p.ink))
                    Text(
                        "Score enquiries with Gemini AI and follow up on WhatsApp in one tap.",
                        style = MaterialTheme.typography.bodySmall.copy(color = p.mute)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    statuses.forEach { st ->
                        val label = st.replaceFirstChar { it.uppercase() }
                        FilterChip(
                            selected = filter == st,
                            onClick = { filter = st },
                            label = { Text(if (st == "all") "All (${leads.size})" else label) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Group,
                        title = "No ${preset.leadsLabel.lowercase()} yet",
                        subtitle = "Add your first ${preset.leadSingular} to track status & generate AI WhatsApp replies.",
                        actionLabel = "Add ${preset.leadSingular}",
                        onAction = { showAdd = true }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { lead ->
                    UpnessCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    lead.name,
                                    style = MaterialTheme.typography.titleMedium.copy(color = p.ink, fontWeight = FontWeight.Bold)
                                )
                                val meta = listOf(lead.phone, lead.source).filter { it.isNotBlank() }.joinToString(" • ")
                                if (meta.isNotBlank()) {
                                    Text(meta, style = MaterialTheme.typography.bodySmall.copy(color = p.mute))
                                }
                            }
                            if (lead.aiScore != null) {
                                ScoreBadge(lead.aiScore)
                            }
                            IconButton(onClick = { toDelete = lead }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = p.mute)
                            }
                        }

                        if (lead.notes.isNotBlank()) {
                            Text(lead.notes, style = MaterialTheme.typography.bodySmall.copy(color = p.ink))
                        }

                        if (lead.aiReason.isNotBlank() || lead.aiFollowup.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = p.soft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (lead.aiReason.isNotBlank()) {
                                        Text(
                                            "AI insight: ${lead.aiReason}",
                                            style = MaterialTheme.typography.labelSmall.copy(color = p.accent, fontWeight = FontWeight.SemiBold)
                                        )
                                    }
                                    if (lead.aiFollowup.isNotBlank()) {
                                        Text(lead.aiFollowup, style = MaterialTheme.typography.bodySmall.copy(color = p.ink))
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("new", "contacted", "qualified", "won", "lost").forEach { st ->
                                FilterChip(
                                    selected = lead.status == st,
                                    onClick = { onStatusChange(lead.id, st) },
                                    label = { Text(st.replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onScoreAi(lead) },
                                enabled = aiState !is AiTaskState.Working,
                                modifier = Modifier.weight(1f).height(48.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (lead.aiScore == null) "AI Score" else "Re-score", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    val msg = lead.aiFollowup.ifBlank { "Namaste ${lead.name}! How can we help you today?" }
                                    openWhatsApp(context, lead.phone, msg)
                                },
                                modifier = Modifier.height(48.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = "WhatsApp", modifier = Modifier.size(18.dp))
                            }
                            OutlinedButton(
                                onClick = { dialPhone(context, lead.phone) },
                                modifier = Modifier.height(48.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = "Call", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAdd) {
        AddLeadDialog(
            leadLabel = preset.leadSingular,
            sourceHint = preset.leadSources.firstOrNull() ?: "Instagram",
            onDismiss = { showAdd = false },
            onSave = { n, ph, em, src, nt ->
                onAdd(n, ph, em, src, nt)
                showAdd = false
            }
        )
    }

    toDelete?.let { lead ->
        DeleteConfirmDialog(
            title = "Delete ${lead.name}?",
            body = "This removes the enquiry from your workspace.",
            onConfirm = { onDelete(lead.id); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
private fun AddLeadDialog(
    leadLabel: String,
    sourceHint: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var source by remember { mutableStateOf(sourceHint) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New $leadLabel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it }, label = { Text("WhatsApp / Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(email, { email = it }, label = { Text("Email (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(source, { source = it }, label = { Text("Source") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notes, { notes = it }, label = { Text("What do they need?") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, phone, email, source, notes) }, enabled = name.isNotBlank()) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
