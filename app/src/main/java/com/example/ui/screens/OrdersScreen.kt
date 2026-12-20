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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Business
import com.example.data.Order
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.UpnessCard
import com.example.ui.components.formatInr
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.LocalBusinessPalette
import com.example.ui.theme.LocalBusinessPreset

@Composable
fun OrdersScreen(
    business: Business,
    orders: List<Order>,
    onAdd: (name: String, phone: String, items: String, amount: Double, payLink: String) -> Unit,
    onUpdate: (orderId: String, status: String?, paymentStatus: String?) -> Unit,
    onDelete: (String) -> Unit
) {
    val p = LocalBusinessPalette.current
    val preset = LocalBusinessPreset.current
    val context = LocalContext.current
    var showAdd by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Order?>(null) }

    val paid = orders.filter { it.paymentStatus == "paid" }.sumOf { it.amount }
    val pending = orders.filter { it.paymentStatus == "unpaid" && it.status != "cancelled" }.sumOf { it.amount }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = p.accent,
                contentColor = p.onAccent
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add order")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(preset.ordersLabel, style = MaterialTheme.typography.headlineMedium.copy(color = p.ink))
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatTile("Collected", formatInr(paid), Icons.Default.Payments, Modifier.weight(1f))
                    StatTile("Unpaid Due", formatInr(pending), Icons.Default.ReceiptLong, Modifier.weight(1f))
                }
            }

            if (orders.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.ReceiptLong,
                        title = "No ${preset.ordersLabel.lowercase()} yet",
                        subtitle = "Track orders, bills, and share payment links over WhatsApp.",
                        actionLabel = "Add entry",
                        onAction = { showAdd = true }
                    )
                }
            } else {
                items(orders.sortedByDescending { it.createdAt?.seconds ?: 0L }, key = { it.id }) { o ->
                    UpnessCard {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(o.customerName, style = MaterialTheme.typography.titleMedium.copy(color = p.ink, fontWeight = FontWeight.Bold))
                                Text(o.items, style = MaterialTheme.typography.bodySmall.copy(color = p.mute))
                            }
                            Text(
                                formatInr(o.amount),
                                style = MaterialTheme.typography.titleLarge.copy(color = p.accent, fontWeight = FontWeight.ExtraBold)
                            )
                            IconButton(onClick = { toDelete = o }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = p.mute)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(o.status.replaceFirstChar { it.uppercase() }, if (o.status == "fulfilled") "ok" else "neutral")
                            StatusPill(
                                o.paymentStatus.replaceFirstChar { it.uppercase() },
                                when (o.paymentStatus) { "paid" -> "ok"; "refunded" -> "bad"; else -> "warn" }
                            )
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("pending", "confirmed", "fulfilled", "cancelled").forEach { st ->
                                FilterChip(selected = o.status == st, onClick = { onUpdate(o.id, st, null) }, label = { Text(st.replaceFirstChar { it.uppercase() }) })
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { onUpdate(o.id, null, if (o.paymentStatus == "paid") "unpaid" else "paid") },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(if (o.paymentStatus == "paid") "Mark Unpaid" else "Mark Paid")
                            }
                            OutlinedButton(
                                onClick = {
                                    val linkPart = if (o.paymentLink.isNotBlank()) "\nPay here: ${o.paymentLink}" else ""
                                    openWhatsApp(context, o.customerPhone, "Namaste ${o.customerName}! Your order at ${business.name}: ${o.items} — ${formatInr(o.amount)}.$linkPart")
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = "Send on WhatsApp", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAdd) {
        AddOrderDialog(
            itemsHint = preset.itemsHint,
            amountHint = preset.amountHint,
            onDismiss = { showAdd = false },
            onSave = { n, ph, it, amt, link ->
                onAdd(n, ph, it, amt, link)
                showAdd = false
            }
        )
    }

    toDelete?.let { o ->
        DeleteConfirmDialog(
            title = "Delete order?",
            body = "Remove ${o.customerName}'s order (${formatInr(o.amount)})?",
            onConfirm = { onDelete(o.id); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
private fun AddOrderDialog(
    itemsHint: String,
    amountHint: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var items by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add order / payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Customer name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it }, label = { Text("WhatsApp / Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(items, { items = it }, label = { Text("Items * ($itemsHint)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(amount, { amount = it }, label = { Text(amountHint) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(link, { link = it }, label = { Text("UPI / Payment link (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, phone, items, amount.toDoubleOrNull() ?: 0.0, link) },
                enabled = name.isNotBlank() && items.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
