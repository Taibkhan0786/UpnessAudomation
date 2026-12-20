package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AiTaskState
import com.example.data.Appointment
import com.example.data.Business
import com.example.data.ContentItem
import com.example.data.Lead
import com.example.data.Order
import com.example.data.PlaybookTask
import com.example.ui.components.PulseHeroBanner
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.TagFlowRow
import com.example.ui.components.UpnessCard
import com.example.ui.components.formatInr
import com.example.ui.theme.LocalBusinessPalette
import com.example.ui.theme.LocalBusinessPreset

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OverviewScreen(
    business: Business,
    leads: List<Lead>,
    appointments: List<Appointment>,
    orders: List<Order>,
    contentItems: List<ContentItem>,
    aiState: AiTaskState,
    onRunAutopilot: () -> Unit,
    onReanalyze: () -> Unit,
    onNavigate: (String) -> Unit,
    onPlaybookClick: (PlaybookTask) -> Unit
) {
    val p = LocalBusinessPalette.current
    val preset = LocalBusinessPreset.current
    val paidRevenue = orders.filter { it.paymentStatus == "paid" }.sumOf { it.amount }
    val activeBookings = appointments.count { it.status == "booked" || it.status == "confirmed" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Greeting Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(preset.emoji, fontSize = 36.sp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = business.name,
                        style = MaterialTheme.typography.headlineMedium.copy(color = p.ink)
                    )
                    Text(
                        text = "${preset.greet}${if (business.city.isNotBlank()) " • ${business.city}" else ""} • ${business.language}",
                        style = MaterialTheme.typography.bodySmall.copy(color = p.mute)
                    )
                }
                StatusPill(
                    label = if (business.autopilotEnabled) "Autopilot ON" else "Manual",
                    tone = if (business.autopilotEnabled) "ok" else "neutral"
                )
            }
        }

        // Pulse Hero Banner
        item {
            PulseHeroBanner(
                title = "Your AI growth engine is ready",
                subtitle = "Run one tap to refresh market research, draft a ready-to-shoot Reel script, and score your newest ${preset.leadsLabel.lowercase()}.",
                actionLabel = if (aiState is AiTaskState.Working) "Running AI..." else "Run Autopilot Now",
                onAction = onRunAutopilot,
                isWorking = aiState is AiTaskState.Working
            )
        }

        // 2x2 KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatTile(
                        label = preset.leadsLabel,
                        value = leads.size.toString(),
                        icon = Icons.Default.Group,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("leads") }
                    )
                    StatTile(
                        label = if (preset.isMedical) "Appointments" else "Bookings",
                        value = activeBookings.toString(),
                        icon = Icons.Default.CalendarMonth,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("bookings") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatTile(
                        label = "Paid Revenue",
                        value = formatInr(paidRevenue),
                        icon = Icons.Default.ReceiptLong,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("orders") }
                    )
                    StatTile(
                        label = preset.marketingLabel,
                        value = contentItems.size.toString(),
                        icon = Icons.Default.MovieCreation,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("marketing") }
                    )
                }
            }
        }

        // Daily Playbook
        item {
            UpnessCard {
                Text("Today's playbook", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                preset.playbook.forEachIndexed { idx, task ->
                    if (idx > 0) HorizontalDivider(color = p.line)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlaybookClick(task) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${idx + 1}.",
                            style = MaterialTheme.typography.titleSmall.copy(color = p.accent, fontWeight = FontWeight.Bold),
                            modifier = Modifier.width(24.dp)
                        )
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodyMedium.copy(color = p.ink),
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open",
                            tint = p.mute,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // AI Business Profile
        item {
            UpnessCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.AutoAwesome, null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Text("AI Business Profile", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                    }
                    TextButton(onClick = onReanalyze, enabled = aiState !is AiTaskState.Working) {
                        Text("Re-analyze")
                    }
                }
                if (business.aiSummary.isNotBlank()) {
                    Text(business.aiSummary, style = MaterialTheme.typography.bodyMedium.copy(color = p.ink))
                } else {
                    Text(
                        "Tap Re-analyze to let Gemini build your target audience, content pillars, USP & setup checklist.",
                        style = MaterialTheme.typography.bodySmall.copy(color = p.mute)
                    )
                }
                if (business.aiTone.isNotBlank()) {
                    StatusPill("Voice: ${business.aiTone}", "accent")
                }
                if (business.aiContentPillars.isNotEmpty()) {
                    Text("Content pillars", style = MaterialTheme.typography.labelMedium.copy(color = p.mute))
                    TagFlowRow(business.aiContentPillars, tone = "tint")
                }
                if (business.aiAudience.isNotEmpty()) {
                    Text("Target audience", style = MaterialTheme.typography.labelMedium.copy(color = p.mute))
                    TagFlowRow(business.aiAudience)
                }
                if (business.setupPayments.isNotBlank() || business.setupReviews.isNotBlank()) {
                    HorizontalDivider(color = p.line)
                    Text("Recommended setup", style = MaterialTheme.typography.labelMedium.copy(color = p.mute))
                    if (business.setupPayments.isNotBlank()) {
                        Text("• Payments: ${business.setupPayments}", style = MaterialTheme.typography.bodySmall.copy(color = p.ink))
                    }
                    if (business.setupFollowers.isNotBlank()) {
                        Text("• Followers: ${business.setupFollowers}", style = MaterialTheme.typography.bodySmall.copy(color = p.ink))
                    }
                    if (business.setupReviews.isNotBlank()) {
                        Text("• Reviews: ${business.setupReviews}", style = MaterialTheme.typography.bodySmall.copy(color = p.ink))
                    }
                }
            }
        }

        // All Modules Quick Launcher
        item {
            UpnessCard {
                Text("Workspace modules", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                val tiles = buildList {
                    add(Triple("orders", Icons.Default.ReceiptLong, preset.ordersLabel))
                    if (preset.isMedical) add(Triple("prescriptions", Icons.Default.Medication, "Prescriptions"))
                    add(Triple("research", Icons.Default.Explore, "Research"))
                    add(Triple("audience", Icons.Default.TrendingUp, preset.audienceLabel))
                    add(Triple("notes", Icons.Default.Description, "Notes"))
                    add(Triple("whatsapp", Icons.Default.Chat, "WhatsApp"))
                    add(Triple("social", Icons.Default.Share, "Social"))
                    add(Triple("autopilot", Icons.Default.RocketLaunch, "Autopilot"))
                    add(Triple("settings", Icons.Default.Settings, "Settings"))
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tiles.forEach { (route, icon, label) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = p.soft,
                            onClick = { onNavigate(route) },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                                Text(label, style = MaterialTheme.typography.labelLarge.copy(color = p.ink))
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
