package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BusinessPresets
import com.example.ui.theme.LocalBusinessPalette
import com.example.ui.theme.UpnessTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    isCreating: Boolean,
    showCancel: Boolean,
    onCancel: () -> Unit,
    onCreate: (name: String, type: String, city: String, website: String, language: String, desc: String, runAi: Boolean) -> Unit
) {
    var selectedType by remember { mutableStateOf("salon") }
    var name by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("Hinglish") }
    var description by remember { mutableStateOf("") }

    val previewPreset = remember(selectedType) { BusinessPresets.byKey(selectedType) }
    val languages = remember { listOf("Hinglish", "English", "Hindi", "Marathi", "Gujarati", "Tamil") }

    UpnessTheme(preset = previewPreset) {
        val p = LocalBusinessPalette.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(p.paper)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (showCancel) {
                        IconButton(onClick = onCancel) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = p.ink)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (showCancel) "Add a business" else "Set up your workspace",
                            style = MaterialTheme.typography.headlineMedium.copy(color = p.ink)
                        )
                        Text(
                            text = "Pick your business type — Upness.ai adapts its theme, playbook & AI.",
                            style = MaterialTheme.typography.bodySmall.copy(color = p.mute)
                        )
                    }
                }

                // Live Preview Header
                Surface(
                    shape = RoundedCornerShape(p.cardRadius),
                    color = p.card,
                    border = BorderStroke(1.5.dp, p.accent)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(previewPreset.emoji, fontSize = 32.sp)
                        Column {
                            Text(
                                text = "${previewPreset.label} OS",
                                style = MaterialTheme.typography.titleMedium.copy(color = p.accent, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Preview: ${previewPreset.leadsLabel} • ${previewPreset.ordersLabel} • ${previewPreset.marketingLabel}",
                                style = MaterialTheme.typography.bodySmall.copy(color = p.mute)
                            )
                        }
                    }
                }

                // Business type picker
                Text("1. Choose business type", style = MaterialTheme.typography.titleSmall.copy(color = p.ink))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BusinessPresets.all.forEach { preset ->
                        val active = preset.key == selectedType
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) p.tint else p.card,
                            border = BorderStroke(if (active) 2.dp else 1.dp, if (active) p.accent else p.line),
                            modifier = Modifier
                                .clickable { selectedType = preset.key }
                                .testTag("type_tile_${preset.key}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(preset.emoji, fontSize = 24.sp)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (active) p.accent else p.ink,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Details Form
                Text("2. Business details", style = MaterialTheme.typography.titleSmall.copy(color = p.ink))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Business name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboard_name_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("City") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = website,
                        onValueChange = { website = it },
                        label = { Text("Website / IG") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Content language", style = MaterialTheme.typography.labelMedium.copy(color = p.mute))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    languages.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { language = lang },
                            label = { Text(lang) }
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("What do you sell & who are your best customers?") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                // CTAs
                Button(
                    onClick = { onCreate(name, selectedType, city, website, language, description, true) },
                    enabled = !isCreating && name.isNotBlank(),
                    shape = RoundedCornerShape(p.buttonRadius),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("launch_with_ai_button")
                ) {
                    if (isCreating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = p.onAccent,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("AI is configuring your workspace...")
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Launch with AI Analysis", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = { onCreate(name, selectedType, city, website, language, description, false) },
                    enabled = !isCreating && name.isNotBlank(),
                    shape = RoundedCornerShape(p.buttonRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Skip AI analysis for now")
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
