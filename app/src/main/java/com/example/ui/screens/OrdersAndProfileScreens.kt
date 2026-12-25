package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.OrderRecord
import com.example.data.QuickoggPricing
import com.example.ui.QuickoggUiState
import com.example.ui.QuickoggViewModel
import com.example.ui.components.PillTone
import com.example.ui.components.QuickoggCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.QuickoggColors

@Composable
fun OrdersScreen(
    orders: List<OrderRecord>,
    onOpenOrder: (String) -> Unit,
    onBrowseHome: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "My Orders",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        if (orders.isEmpty()) {
            item {
                QuickoggCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = QuickoggColors.current.muted,
                            modifier = Modifier.size(48.dp),
                        )
                        Text(
                            text = "No orders yet. Your saved orders will show here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = QuickoggColors.current.muted,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = onBrowseHome,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("Browse Menu")
                        }
                    }
                }
            }
        } else {
            items(orders, key = { it.oid }) { order ->
                Surface(
                    onClick = { onOpenOrder(order.oid) },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, QuickoggColors.current.line),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("order_item_${order.oid}"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "#${order.oid}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            StatusPill(
                                text = order.status,
                                tone = when (order.status) {
                                    "Completed" -> PillTone.GREEN
                                    "Cancelled" -> PillTone.BAD
                                    "Ready", "Picked" -> PillTone.BLUE
                                    else -> PillTone.WARN
                                },
                            )
                        }
                        Text(
                            text = "${QuickoggViewModel.formatWhen(order.createdAtMillis)} · ${order.restaurantName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickoggColors.current.muted,
                        )
                        Text(
                            text = "Bus: ${order.busName} · Stop: ${order.deliveryStop} · Seat ${order.seat}",
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickoggColors.current.wordmark,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = order.items.joinToString(", ") { "${it.qty}× ${it.name}" },
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = QuickoggPricing.formatRupees(order.total),
                                style = MaterialTheme.typography.titleLarge,
                                color = QuickoggColors.current.wordmark,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    state: QuickoggUiState,
    viewModel: QuickoggViewModel,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        item {
            QuickoggCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Saved Passenger Details (No Login Needed)",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    OutlinedTextField(
                        value = state.profile.name,
                        onValueChange = { viewModel.updateProfileDraft(name = it) },
                        label = { Text("Your name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input"),
                    )
                    OutlinedTextField(
                        value = state.profile.phone,
                        onValueChange = { viewModel.updateProfileDraft(phone = it.filter(Char::isDigit).take(10)) },
                        label = { Text("Mobile number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_phone_input"),
                    )
                    Button(
                        onClick = { viewModel.saveProfileFromScreen() },
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("profile_save_button"),
                    ) {
                        Text("Save on this phone")
                    }
                }
            }
        }

        item {
            QuickoggCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Quickogg Pricing & Payment",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text("• Food subtotal up to ₹100: ₹20 platform fee", style = MaterialTheme.typography.bodyMedium)
                    Text("• Food subtotal above ₹100: ₹25 platform fee", style = MaterialTheme.typography.bodyMedium)
                    Text("• Delivery charge: ₹15 per order", style = MaterialTheme.typography.bodyMedium)
                    Text("• Payment method: Cash on Delivery (COD) only", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            QuickoggCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "About Quickogg",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Quickogg brings affordable food and refreshments to bus passengers. Serving passengers on the Raxaul → Patna bus route, Bihar.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "Founder: Anurag Singh · Co-founders: Ritik Singh, Aditya Singh",
                        style = MaterialTheme.typography.bodySmall,
                        color = QuickoggColors.current.muted,
                    )
                }
            }
        }
    }
}
