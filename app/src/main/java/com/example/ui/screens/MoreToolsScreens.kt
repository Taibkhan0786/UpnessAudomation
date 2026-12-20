package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiTaskState
import com.example.data.AutopilotRun
import com.example.data.Business
import com.example.data.BusinessPresets
import com.example.data.Note
import com.example.data.Prescription
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PulseHeroBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.UpnessCard
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.LocalBusinessPalette

// ---------- PRESCRIPTIONS (Clinic & Hospital) ----------
@Composable
fun PrescriptionsScreen(
    business: Business,
    prescriptions: List<Prescription>,
    onAdd: (name: String, phone: String, age: Long?, gender: String, diagnosis: String, meds: String, advice: String, followup: String, doctor: String) -> Unit,
    onDelete: (String) -> Unit
) {
    val p = LocalBusinessPalette.current
    val context = LocalContext.current
    var showAdd by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = p.accent, contentColor = p.onAccent) {
                Icon(Icons.Default.Add, contentDescription = "Add prescription")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Prescriptions", style = MaterialTheme.typography.headlineMedium.copy(color = p.ink)) }
            if (prescriptions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Medication,
                        title = "No prescriptions yet",
                        subtitle = "Create digital Rx records and send them straight to patients on WhatsApp.",
                        actionLabel = "New Prescription",
                        onAction = { showAdd = true }
                    )
                }
            } else {
                items(prescriptions.sortedByDescending { it.createdAt?.seconds ?: 0L }, key = { it.id }) { rx ->
                    UpnessCard {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rx.patientName, style = MaterialTheme.typography.titleMedium.copy(color = p.ink, fontWeight = FontWeight.Bold))
                                val meta = listOfNotNull(rx.age?.let { "$it yrs" }, rx.gender.ifBlank { null }, rx.doctor.ifBlank { null }).joinToString(" • ")
                                if (meta.isNotBlank()) Text(meta, style = MaterialTheme.typography.bodySmall.copy(color = p.mute))
                            }
                            IconButton(onClick = { onDelete(rx.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = p.mute)
                            }
                        }
                        if (rx.diagnosis.isNotBlank()) Text("Diagnosis: ${rx.diagnosis}", style = MaterialTheme.typography.bodySmall.copy(color = p.accent, fontWeight = FontWeight.SemiBold))
                        if (rx.medicinesText.isNotBlank()) Text("Rx:\n${rx.medicinesText}", style = MaterialTheme.typography.bodySmall.copy(color = p.ink))
                        if (rx.advice.isNotBlank()) Text("Advice: ${rx.advice}", style = MaterialTheme.typography.bodySmall.copy(color = p.mute))
                        if (rx.followupDate.isNotBlank()) StatusPill("Follow-up: ${rx.followupDate}", "accent")
                        OutlinedButton(
                            onClick = {
                                val msg = "Prescription — ${business.name}\nPatient: ${rx.patientName}\nDiagnosis: ${rx.diagnosis}\n\nMedicines:\n${rx.medicinesText}\n\nAdvice: ${rx.advice}${if (rx.followupDate.isNotBlank()) "\nFollow-up: ${rx.followupDate}" else ""}"
                                openWhatsApp(context, rx.patientPhone, msg)
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.Chat, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Send Rx on WhatsApp")
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var age by remember { mutableStateOf("") }
        var gender by remember { mutableStateOf("") }
        var diagnosis by remember { mutableStateOf("") }
        var meds by remember { mutableStateOf("") }
        var advice by remember { mutableStateOf("") }
        var followup by remember { mutableStateOf("") }
        var doctor by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("New prescription") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Patient name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(phone, { phone = it }, label = { Text("WhatsApp / Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(age, { age = it.filter { c -> c.isDigit() } }, label = { Text("Age") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(gender, { gender = it }, label = { Text("Gender") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(doctor, { doctor = it }, label = { Text("Doctor") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(diagnosis, { diagnosis = it }, label = { Text("Diagnosis") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(meds, { meds = it }, label = { Text("Medicines & dosage") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(advice, { advice = it }, label = { Text("Advice") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(followup, { followup = it }, label = { Text("Follow-up date") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAdd(name, phone, age.toLongOrNull(), gender, diagnosis, meds, advice, followup, doctor)
                    showAdd = false
                }, enabled = name.isNotBlank()) { Text("Save Rx") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

// ---------- NOTES ----------
@Composable
fun NotesScreen(
    notes: List<Note>,
    onAdd: (name: String, phone: String, body: String) -> Unit,
    onTogglePin: (Note) -> Unit,
    onDelete: (String) -> Unit
) {
    val p = LocalBusinessPalette.current
    var showAdd by remember { mutableStateOf(false) }
    val sorted = remember(notes) { notes.sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.createdAt?.seconds ?: 0L }) }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = p.accent, contentColor = p.onAccent) {
                Icon(Icons.Default.Add, contentDescription = "Add note")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Customer Notes", style = MaterialTheme.typography.headlineMedium.copy(color = p.ink)) }
            if (sorted.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Description,
                        title = "No notes yet",
                        subtitle = "Save preferences, reminders & follow-up notes per customer.",
                        actionLabel = "Add note",
                        onAction = { showAdd = true }
                    )
                }
            } else {
                items(sorted, key = { it.id }) { n ->
                    UpnessCard {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                if (n.customerName.isNotBlank()) {
                                    Text(n.customerName, style = MaterialTheme.typography.titleSmall.copy(color = p.accent, fontWeight = FontWeight.Bold))
                                }
                                if (n.customerPhone.isNotBlank()) {
                                    Text(n.customerPhone, style = MaterialTheme.typography.labelSmall.copy(color = p.mute))
                                }
                            }
                            IconButton(onClick = { onTogglePin(n) }) {
                                Icon(Icons.Default.PushPin, contentDescription = if (n.pinned) "Unpin" else "Pin", tint = if (n.pinned) p.accent else p.mute)
                            }
                            IconButton(onClick = { onDelete(n.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = p.mute)
                            }
                        }
                        Text(n.body, style = MaterialTheme.typography.bodyMedium.copy(color = p.ink))
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("New note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Customer name (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(phone, { phone = it }, label = { Text("Phone (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(body, { body = it }, label = { Text("Note *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { onAdd(name, phone, body); showAdd = false }, enabled = body.isNotBlank()) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

// ---------- WHATSAPP HUB ----------
@Composable
fun WhatsAppScreen(
    business: Business,
    onSaveHandles: (wa: String, ig: String, igF: Long, fb: String, fbF: Long) -> Unit
) {
    val p = LocalBusinessPalette.current
    val context = LocalContext.current
    var waNumber by remember(business.id) { mutableStateOf(business.whatsappNumber) }
    var testPhone by remember { mutableStateOf("") }

    val templates = remember(business.name) {
        listOf(
            "Booking Confirmation" to "Namaste! Your booking at ${business.name} is confirmed. See you soon!",
            "Tomorrow Reminder" to "Friendly reminder from ${business.name}: Your slot is scheduled for tomorrow. Reply YES to confirm.",
            "No-show Rebook" to "We missed you today at ${business.name}! Reply anytime to pick a new convenient slot.",
            "Google Review Request" to "Thank you for visiting ${business.name}! Could you spare 20 seconds to leave us a quick Google review? 🙏",
            "Festival Offer" to "Special offer this week at ${business.name}! Reply BOOK to claim your slot before seats fill up."
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("WhatsApp Hub", style = MaterialTheme.typography.headlineMedium.copy(color = p.ink)) }
        item {
            UpnessCard {
                Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Business WhatsApp", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                    StatusPill(business.whatsappStatus.ifBlank { "Not configured" }, if (business.whatsappNumber.isNotBlank()) "ok" else "neutral")
                }
                OutlinedTextField(waNumber, { waNumber = it }, label = { Text("WhatsApp Business Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = { onSaveHandles(waNumber, business.instagramHandle, business.instagramFollowers, business.facebookPage, business.facebookFollowers) },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Save Number") }
            }
        }
        item {
            UpnessCard {
                Text("1-Tap Message Templates", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                OutlinedTextField(testPhone, { testPhone = it }, label = { Text("Recipient phone (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                templates.forEachIndexed { idx, (label, text) ->
                    if (idx > 0) HorizontalDivider(color = p.line)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(label, style = MaterialTheme.typography.titleSmall.copy(color = p.accent))
                        Text(text, style = MaterialTheme.typography.bodySmall.copy(color = p.ink))
                        OutlinedButton(onClick = { openWhatsApp(context, testPhone, text) }, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.Default.Chat, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Send via WhatsApp")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

// ---------- SOCIAL CONNECT ----------
@Composable
fun SocialScreen(
    business: Business,
    onSaveHandles: (wa: String, ig: String, igF: Long, fb: String, fbF: Long) -> Unit
) {
    val p = LocalBusinessPalette.current
    var ig by remember(business.id) { mutableStateOf(business.instagramHandle) }
    var igF by remember(business.id) { mutableStateOf(business.instagramFollowers.toString()) }
    var fb by remember(business.id) { mutableStateOf(business.facebookPage) }
    var fbF by remember(business.id) { mutableStateOf(business.facebookFollowers.toString()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Social Accounts", style = MaterialTheme.typography.headlineMedium.copy(color = p.ink)) }
        item {
            UpnessCard {
                Text("Instagram Professional", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                OutlinedTextField(ig, { ig = it }, label = { Text("@username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(igF, { igF = it.filter { c -> c.isDigit() } }, label = { Text("Followers") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            UpnessCard {
                Text("Facebook Page", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                OutlinedTextField(fb, { fb = it }, label = { Text("Page URL or name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(fbF, { fbF = it.filter { c -> c.isDigit() } }, label = { Text("Page followers") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            Button(
                onClick = { onSaveHandles(business.whatsappNumber, ig, igF.toLongOrNull() ?: 0L, fb, fbF.toLongOrNull() ?: 0L) },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Save Social Accounts", fontWeight = FontWeight.Bold) }
        }
    }
}

// ---------- AUTOPILOT ----------
@Composable
fun AutopilotScreen(
    business: Business,
    runs: List<AutopilotRun>,
    aiState: AiTaskState,
    onToggle: (Boolean) -> Unit,
    onRunNow: () -> Unit
) {
    val p = LocalBusinessPalette.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Autopilot", style = MaterialTheme.typography.headlineMedium.copy(color = p.ink)) }
        item {
            PulseHeroBanner(
                title = "One-tap AI Operations Cycle",
                subtitle = "Runs market research, writes a fresh Reel script, and scores up to 2 unscored leads with WhatsApp follow-ups.",
                actionLabel = if (aiState is AiTaskState.Working) "Running..." else "Run Autopilot Now",
                onAction = onRunNow,
                isWorking = aiState is AiTaskState.Working
            )
        }
        item {
            UpnessCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Autopilot mode", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                        Text("Track daily AI marketing & ops cycles for ${business.name}.", style = MaterialTheme.typography.bodySmall.copy(color = p.mute))
                    }
                    Switch(checked = business.autopilotEnabled, onCheckedChange = onToggle)
                }
            }
        }
        if (runs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.RocketLaunch,
                    title = "No autopilot runs yet",
                    subtitle = "Tap Run Autopilot Now to kick off your first automated cycle."
                )
            }
        } else {
            items(runs.sortedByDescending { it.createdAt?.seconds ?: 0L }, key = { it.id }) { run ->
                UpnessCard {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(run.summary, style = MaterialTheme.typography.titleSmall.copy(color = p.ink), modifier = Modifier.weight(1f))
                        StatusPill(run.status.replaceFirstChar { it.uppercase() }, if (run.status == "completed") "ok" else "warn")
                    }
                    run.stepsText.forEach { Text(it, style = MaterialTheme.typography.bodySmall.copy(color = p.mute)) }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

// ---------- SETTINGS ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    business: Business,
    userEmail: String?,
    aiState: AiTaskState,
    onSave: (name: String, type: String, city: String, website: String, lang: String, desc: String, bookingEnabled: Boolean) -> Unit,
    onReanalyze: () -> Unit,
    onAddNewBusiness: () -> Unit,
    onDeleteBusiness: () -> Unit,
    onSignOut: () -> Unit
) {
    val p = LocalBusinessPalette.current
    var name by remember(business.id) { mutableStateOf(business.name) }
    var type by remember(business.id) { mutableStateOf(business.type) }
    var city by remember(business.id) { mutableStateOf(business.city) }
    var website by remember(business.id) { mutableStateOf(business.website) }
    var language by remember(business.id) { mutableStateOf(business.language) }
    var desc by remember(business.id) { mutableStateOf(business.description) }
    var bookingEnabled by remember(business.id) { mutableStateOf(business.bookingEnabled) }
    var confirmDelete by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Settings", style = MaterialTheme.typography.headlineMedium.copy(color = p.ink)) }
        item {
            UpnessCard {
                Text("Business profile & theme", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                OutlinedTextField(name, { name = it }, label = { Text("Business name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Workspace theme (business type)", style = MaterialTheme.typography.labelSmall.copy(color = p.mute))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BusinessPresets.all.forEach { pr ->
                        FilterChip(selected = type == pr.key, onClick = { type = pr.key }, label = { Text("${pr.emoji} ${pr.label}") })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(city, { city = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(language, { language = it }, label = { Text("Language") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(website, { website = it }, label = { Text("Website") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Booking flow enabled", style = MaterialTheme.typography.bodyMedium.copy(color = p.ink))
                    Switch(checked = bookingEnabled, onCheckedChange = { bookingEnabled = it })
                }
                Button(
                    onClick = { onSave(name, type, city, website, language, desc, bookingEnabled) },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Save Changes", fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = onReanalyze,
                    enabled = aiState !is AiTaskState.Working,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Re-run AI Analysis")
                }
            }
        }
        item {
            UpnessCard {
                Text("Account & workspaces", style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                if (!userEmail.isNullOrBlank()) {
                    Text("Signed in as $userEmail", style = MaterialTheme.typography.bodySmall.copy(color = p.mute))
                }
                OutlinedButton(onClick = onAddNewBusiness, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add Another Business")
                }
                OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out")
                }
                TextButton(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Delete This Business")
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    if (confirmDelete) {
        DeleteConfirmDialog(
            title = "Delete ${business.name}?",
            body = "This removes this business workspace from your account.",
            onConfirm = { confirmDelete = false; onDeleteBusiness() },
            onDismiss = { confirmDelete = false }
        )
    }
}
