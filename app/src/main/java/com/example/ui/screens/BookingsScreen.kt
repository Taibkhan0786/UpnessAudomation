package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Schedule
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
import com.example.data.Appointment
import com.example.data.Business
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.UpnessCard
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.LocalBusinessPalette
import com.example.ui.theme.LocalBusinessPreset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BookingsScreen(
    business: Business,
    appointments: List<Appointment>,
    onAdd: (name: String, phone: String, service: String, staff: String, date: String, slot: String, notes: String) -> Unit,
    onStatusChange: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    val p = LocalBusinessPalette.current
    val preset = LocalBusinessPreset.current
    val context = LocalContext.current
    var showAdd by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Appointment?>(null) }
    val heading = if (preset.isMedical) "Appointments" else "Bookings"

    val sorted = remember(appointments) {
        appointments.sortedWith(compareBy({ it.dateLabel }, { it.slotTime }))
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = p.accent,
                contentColor = p.onAccent,
                modifier = Modifier.testTag("add_booking_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Book $heading")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(heading, style = MaterialTheme.typography.headlineMedium.copy(color = p.ink))
                    Text(
                        "Pick day & slot tailored to ${preset.label} and send instant WhatsApp confirmations.",
                        style = MaterialTheme.typography.bodySmall.copy(color = p.mute)
                    )
                }
            }

            if (sorted.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.CalendarMonth,
                        title = "No ${heading.lowercase()} scheduled",
                        subtitle = "Add a slot to track attendance and send WhatsApp reminders.",
                        actionLabel = "Book a slot",
                        onAction = { showAdd = true }
                    )
                }
            } else {
                items(sorted, key = { it.id }) { a ->
                    val pillTone = when (a.status) {
                        "confirmed", "completed" -> "ok"
                        "no_show", "cancelled" -> "bad"
                        else -> "warn"
                    }
                    UpnessCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(a.customerName, style = MaterialTheme.typography.titleMedium.copy(color = p.ink, fontWeight = FontWeight.Bold))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Schedule, null, tint = p.accent, modifier = Modifier.size(14.dp))
                                    Text("${a.dateLabel} • ${a.slotTime}", style = MaterialTheme.typography.bodySmall.copy(color = p.accent, fontWeight = FontWeight.SemiBold))
                                }
                            }
                            StatusPill(a.status.replace("_", " ").replaceFirstChar { it.uppercase() }, pillTone)
                            IconButton(onClick = { toDelete = a }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = p.mute)
                            }
                        }

                        val detail = listOf(a.service, a.staff, a.customerPhone).filter { it.isNotBlank() }.joinToString(" • ")
                        if (detail.isNotBlank()) Text(detail, style = MaterialTheme.typography.bodySmall.copy(color = p.mute))
                        if (a.notes.isNotBlank()) Text(a.notes, style = MaterialTheme.typography.bodySmall.copy(color = p.ink))

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("booked", "confirmed", "completed", "no_show", "cancelled").forEach { st ->
                                FilterChip(
                                    selected = a.status == st,
                                    onClick = { onStatusChange(a.id, st) },
                                    label = { Text(st.replace("_", " ").replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val msg = when (a.status) {
                                    "no_show" -> "Namaste ${a.customerName}, we missed you at ${business.name} today (${a.slotTime}). Reply to rebook your slot!"
                                    else -> "Namaste ${a.customerName}! Your ${if (preset.isMedical) "appointment" else "booking"} at ${business.name} is confirmed for ${a.dateLabel} at ${a.slotTime}${if (a.service.isNotBlank()) " (${a.service})" else ""}."
                                }
                                openWhatsApp(context, a.customerPhone, msg)
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.Chat, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (a.status == "no_show") "Send Rebook Nudge" else "Send WhatsApp Reminder")
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAdd) {
        val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
        AddAppointmentDialog(
            slots = preset.slots,
            defaultDate = today,
            onDismiss = { showAdd = false },
            onSave = { n, ph, svc, stf, dt, sl, nt ->
                onAdd(n, ph, svc, stf, dt, sl, nt)
                showAdd = false
            }
        )
    }

    toDelete?.let { item ->
        DeleteConfirmDialog(
            title = "Delete booking?",
            body = "Remove ${item.customerName}'s slot on ${item.dateLabel} at ${item.slotTime}?",
            onConfirm = { onDelete(item.id); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddAppointmentDialog(
    slots: List<String>,
    defaultDate: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var service by remember { mutableStateOf("") }
    var staff by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(defaultDate) }
    var slot by remember { mutableStateOf(slots.firstOrNull() ?: "10:00") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Book slot") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Customer / Patient *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it }, label = { Text("WhatsApp / Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(service, { service = it }, label = { Text("Service") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(staff, { staff = it }, label = { Text("Staff / Dr.") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(date, { date = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Select time slot", style = MaterialTheme.typography.labelSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    slots.take(10).forEach { s ->
                        FilterChip(selected = slot == s, onClick = { slot = s }, label = { Text(s) })
                    }
                }
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, phone, service, staff, date, slot, notes) },
                enabled = name.isNotBlank() && date.isNotBlank()
            ) { Text("Book") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
