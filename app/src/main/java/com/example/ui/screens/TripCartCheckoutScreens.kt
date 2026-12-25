package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderRecord
import com.example.data.QuickoggCatalog
import com.example.data.QuickoggPricing
import com.example.ui.QuickoggUiState
import com.example.ui.QuickoggViewModel
import com.example.ui.components.FoodPhoto
import com.example.ui.components.PillTone
import com.example.ui.components.PricingBreakdownCard
import com.example.ui.components.QuantityStepper
import com.example.ui.components.QuickoggCard
import com.example.ui.components.QuickoggTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.TripSummaryCard
import com.example.ui.theme.QuickoggColors
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripScreen(
    state: QuickoggUiState,
    viewModel: QuickoggViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val route = QuickoggCatalog.ROUTES["raxaul-patna"]!!
    var busName by remember(state.trip.busName) { mutableStateOf(state.trip.busName.ifBlank { state.profile.busName }) }
    var selectedStop by remember(state.trip.stop) { mutableStateOf(state.trip.stop) }
    var timeHhMm by remember(state.trip.arriveAtMillis) {
        mutableStateOf(
            if (state.trip.arriveAtMillis > System.currentTimeMillis()) {
                QuickoggViewModel.formatHhMm(state.trip.arriveAtMillis)
            } else {
                ""
            },
        )
    }
    var stopExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        QuickoggTopBar(title = "Your Trip", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                QuickoggCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OutlinedTextField(
                            value = route.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Route") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = busName,
                            onValueChange = { busName = it },
                            label = { Text("Bus name") },
                            placeholder = { Text("e.g. Maa Laxmi Bihar Express") },
                            singleLine = true,
                            isError = state.tripErrors.containsKey("bus"),
                            supportingText = state.tripErrors["bus"]?.let { { Text(it) } },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("trip_bus_input"),
                        )

                        ExposedDropdownMenuBox(
                            expanded = stopExpanded,
                            onExpandedChange = { stopExpanded = !stopExpanded },
                        ) {
                            OutlinedTextField(
                                value = selectedStop,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Delivery stop") },
                                placeholder = { Text("Select your stop") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stopExpanded) },
                                isError = state.tripErrors.containsKey("stop"),
                                supportingText = state.tripErrors["stop"]?.let { { Text(it) } },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("trip_stop_dropdown"),
                            )
                            ExposedDropdownMenu(
                                expanded = stopExpanded,
                                onDismissRequest = { stopExpanded = false },
                            ) {
                                route.stops.forEach { stop ->
                                    DropdownMenuItem(
                                        text = {
                                            val suffix = if (stop == "Ramgarhwa") " (Partner restaurants live)" else ""
                                            Text("$stop$suffix")
                                        },
                                        onClick = {
                                            selectedStop = stop
                                            stopExpanded = false
                                        },
                                    )
                                }
                            }
                        }

                        val openTimePicker = {
                            val cal = Calendar.getInstance()
                            val initH = (cal.get(Calendar.HOUR_OF_DAY) + 2) % 24
                            val initM = cal.get(Calendar.MINUTE)
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    timeHhMm = String.format(Locale.ENGLISH, "%02d:%02d", h, m)
                                },
                                initH,
                                initM,
                                false,
                            ).show()
                        }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = timeHhMm,
                                onValueChange = { },
                                readOnly = true,
                                label = { Text("Bus arrival time at stop (IST)") },
                                placeholder = { Text("Tap to choose time") },
                                leadingIcon = { Icon(Icons.Default.AccessTime, contentDescription = null) },
                                isError = state.tripErrors.containsKey("time"),
                                supportingText = state.tripErrors["time"]?.let { { Text(it) } },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("trip_time_field"),
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable(onClick = openTimePicker),
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val cal = Calendar.getInstance()
                                    cal.add(Calendar.HOUR_OF_DAY, 2)
                                    timeHhMm = String.format(
                                        Locale.ENGLISH,
                                        "%02d:%02d",
                                        cal.get(Calendar.HOUR_OF_DAY),
                                        cal.get(Calendar.MINUTE),
                                    )
                                },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Set +2 hrs")
                            }
                            Text(
                                text = "Check time with ticket/conductor. Food must be ready before arrival.",
                                style = MaterialTheme.typography.bodySmall,
                                color = QuickoggColors.current.muted,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        viewModel.saveTrip(
                            routeId = route.id,
                            busName = busName,
                            stop = selectedStop,
                            timeHhMm = timeHhMm,
                        )
                    },
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("trip_save_button"),
                ) {
                    Text("Show restaurants", style = MaterialTheme.typography.titleMedium)
                }
            }

            if (viewModel.tripReady(state.trip)) {
                item {
                    OutlinedButton(
                        onClick = {
                            viewModel.clearTrip()
                            onBack()
                        },
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text("Clear trip & browse all")
                    }
                }
            }
        }
    }
}

@Composable
fun CartScreen(
    state: QuickoggUiState,
    viewModel: QuickoggViewModel,
    onBack: () -> Unit,
    onBrowseFood: () -> Unit,
    onOpenTrip: () -> Unit,
    onContinueDetails: () -> Unit,
) {
    val lines = state.cart.lines.entries.toList()
    val restaurant = QuickoggCatalog.restaurantById(state.cart.restaurantId)
    val pricing = viewModel.cartPricing(state.cart)
    val blockReason = if (lines.isNotEmpty()) viewModel.cartBlockReason(state) else null
    val tripReady = viewModel.tripReady(state.trip)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        QuickoggTopBar(
            title = "Your Cart",
            onBack = onBack,
            trailing = {
                if (lines.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.clearCart() },
                        modifier = Modifier.testTag("cart_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear cart",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
        )

        if (lines.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 80.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = QuickoggColors.current.muted,
                        modifier = Modifier.size(64.dp),
                    )
                    Text(
                        text = "Your cart is empty.",
                        style = MaterialTheme.typography.titleLarge,
                        color = QuickoggColors.current.muted,
                    )
                    Button(
                        onClick = onBrowseFood,
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier.height(50.dp),
                    ) {
                        Text("Browse food", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            return
        }

        LazyColumn(
            contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (restaurant != null) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Store,
                            contentDescription = null,
                            tint = QuickoggColors.current.wordmark,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Ordering from ${restaurant.name} (single restaurant per order)",
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickoggColors.current.muted,
                        )
                    }
                }
            }

            item {
                TripSummaryCard(
                    trip = state.trip,
                    tripReady = tripReady,
                    onEditTrip = onOpenTrip,
                )
            }

            if (blockReason != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = QuickoggColors.current.warnBg,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = blockReason,
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickoggColors.current.warnFg,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            items(lines, key = { it.key }) { (foodId, qty) ->
                val food = QuickoggCatalog.foodById(foodId) ?: return@items
                QuickoggCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        FoodPhoto(
                            imageRes = food.imageRes,
                            contentDescription = food.name,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.size(64.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = food.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${QuickoggPricing.formatRupees(food.price)} each",
                                style = MaterialTheme.typography.bodySmall,
                                color = QuickoggColors.current.muted,
                            )
                            Text(
                                text = QuickoggPricing.formatRupees(food.price * qty),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            QuantityStepper(
                                qty = qty,
                                onDecrease = { viewModel.updateCartQty(foodId, qty - 1) },
                                onIncrease = { viewModel.updateCartQty(foodId, qty + 1) },
                            )
                            Text(
                                text = "Remove",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .clickable { viewModel.updateCartQty(foodId, 0) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("remove_cart_$foodId"),
                            )
                        }
                    }
                }
            }

            item {
                PricingBreakdownCard(pricing = pricing)
            }

            item {
                Button(
                    onClick = {
                        if (!tripReady) onOpenTrip() else onContinueDetails()
                    },
                    enabled = !tripReady || blockReason == null,
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("cart_continue_button"),
                ) {
                    Text(
                        text = if (!tripReady) "Set Bus Trip to Continue" else "Continue to Details",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailsScreen(
    state: QuickoggUiState,
    viewModel: QuickoggViewModel,
    onBack: () -> Unit,
    onOpenTrip: () -> Unit,
) {
    val stops = QuickoggCatalog.ROUTES[state.trip.routeId]?.stops.orEmpty()
    var boardExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        QuickoggTopBar(title = "Order Details", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                QuickoggCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Customer details (No login required)",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        OutlinedTextField(
                            value = state.profile.name,
                            onValueChange = { viewModel.updateProfileDraft(name = it) },
                            label = { Text("Passenger name") },
                            placeholder = { Text("e.g. Anurag Singh") },
                            singleLine = true,
                            isError = state.detailErrors.containsKey("name"),
                            supportingText = state.detailErrors["name"]?.let { { Text(it) } },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("details_name_input"),
                        )
                        OutlinedTextField(
                            value = state.profile.phone,
                            onValueChange = { viewModel.updateProfileDraft(phone = it.filter(Char::isDigit).take(10)) },
                            label = { Text("Mobile number") },
                            placeholder = { Text("10-digit number") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            isError = state.detailErrors.containsKey("phone"),
                            supportingText = state.detailErrors["phone"]?.let { { Text(it) } },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("details_phone_input"),
                        )
                    }
                }
            }

            item {
                QuickoggCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Bus details", style = MaterialTheme.typography.titleLarge)
                        TripSummaryCard(
                            trip = state.trip,
                            tripReady = viewModel.tripReady(state.trip),
                            onEditTrip = onOpenTrip,
                        )
                        OutlinedTextField(
                            value = state.profile.seat,
                            onValueChange = { viewModel.updateProfileDraft(seat = it.take(10)) },
                            label = { Text("Seat number") },
                            placeholder = { Text("e.g. 12A") },
                            singleLine = true,
                            isError = state.detailErrors.containsKey("seat"),
                            supportingText = state.detailErrors["seat"]?.let { { Text(it) } },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("details_seat_input"),
                        )

                        ExposedDropdownMenuBox(
                            expanded = boardExpanded,
                            onExpandedChange = { boardExpanded = !boardExpanded },
                        ) {
                            OutlinedTextField(
                                value = state.profile.boardingPoint,
                                onValueChange = { viewModel.updateProfileDraft(boardingPoint = it) },
                                label = { Text("Boarding stop") },
                                placeholder = { Text("Select boarding stop") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = boardExpanded) },
                                isError = state.detailErrors.containsKey("board"),
                                supportingText = state.detailErrors["board"]?.let { { Text(it) } },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryEditable)
                                    .testTag("details_board_input"),
                            )
                            ExposedDropdownMenu(
                                expanded = boardExpanded,
                                onDismissRequest = { boardExpanded = false },
                            ) {
                                stops.forEach { stop ->
                                    DropdownMenuItem(
                                        text = { Text(stop) },
                                        onClick = {
                                            viewModel.updateProfileDraft(boardingPoint = stop)
                                            boardExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                QuickoggCard {
                    OutlinedTextField(
                        value = state.profile.notes,
                        onValueChange = { viewModel.updateProfileDraft(notes = it.take(200)) },
                        label = { Text("Additional instructions (optional)") },
                        placeholder = { Text("Less spicy, call me at the stop…") },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item {
                Button(
                    onClick = { viewModel.validateAndProceedToPayment() },
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("details_continue_payment"),
                ) {
                    Text("Continue to Payment", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
fun PaymentScreen(
    state: QuickoggUiState,
    viewModel: QuickoggViewModel,
    onBack: () -> Unit,
) {
    val restaurant = QuickoggCatalog.restaurantById(state.cart.restaurantId)
    val pricing = viewModel.cartPricing(state.cart)
    val itemSummary = state.cart.lines.entries.mapNotNull { (id, qty) ->
        QuickoggCatalog.foodById(id)?.let { "$qty × ${it.name}" }
    }.joinToString(", ")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        QuickoggTopBar(title = "Payment", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                QuickoggCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = restaurant?.name ?: "Quickogg",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = itemSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = QuickoggColors.current.muted,
                        )
                    }
                }
            }

            item {
                PricingBreakdownCard(pricing = pricing)
            }

            item {
                Text(
                    text = "Payment Method",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            // Strictly Cash on Delivery ONLY (No UPI, No online payment, No payment gateway)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = QuickoggColors.current.softGreen,
                    border = BorderStroke(2.dp, QuickoggColors.current.orange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_cod_option"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(QuickoggColors.current.orange, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Cash on Delivery (COD)",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Pay cash when your food arrives at your bus stop. Only COD is supported.",
                                style = MaterialTheme.typography.bodySmall,
                                color = QuickoggColors.current.muted,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(QuickoggColors.current.orange, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(QuickoggColors.current.orangeLight, QuickoggColors.current.orange),
                            ),
                            RoundedCornerShape(30.dp),
                        )
                        .clickable(enabled = !state.isPlacingOrder) {
                            viewModel.placeCashOnDeliveryOrder()
                        }
                        .testTag("place_cod_order_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (state.isPlacingOrder) "Placing order…" else "Place Order ${QuickoggPricing.formatRupees(pricing.finalTotal)} (COD)",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
fun ConfirmOrderScreen(
    order: OrderRecord?,
    state: QuickoggUiState,
    viewModel: QuickoggViewModel,
    onBackHome: () -> Unit,
) {
    if (order == null) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            QuickoggTopBar(title = "Order", onBack = onBackHome)
            EmptyNoticeCard("Order not found on this phone.", "Back to Home", onBackHome)
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Order saved",
                    tint = Color.White,
                    modifier = Modifier.size(64.dp),
                )
            }
        }
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Order Placed!",
                    style = MaterialTheme.typography.displaySmall,
                    color = QuickoggColors.current.wordmark,
                )
                Text(
                    text = "Your order details are saved locally on this device. Backend sync for Restaurant, Delivery Partner, and Admin apps is not connected yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = QuickoggColors.current.softGreen,
                border = BorderStroke(1.5.dp, QuickoggColors.current.line),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Order #${order.oid}",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = order.restaurantName,
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickoggColors.current.muted,
                        )
                        order.items.forEach { item ->
                            Text(
                                text = "${item.qty} × ${item.name}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Final Total: ${QuickoggPricing.formatRupees(order.total)} (COD)",
                            style = MaterialTheme.typography.titleLarge,
                            color = QuickoggColors.current.wordmark,
                        )
                    }
                }
            }
        }

        item {
            QuickoggCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Order & Bus Tracking", style = MaterialTheme.typography.titleMedium)
                    StatusPill(
                        text = "${order.status} (Saved locally — awaiting backend sync)",
                        tone = PillTone.WARN,
                    )
                    HorizontalDivider(color = QuickoggColors.current.line, modifier = Modifier.padding(vertical = 4.dp))
                    DetailKV("Passenger", order.customerName)
                    DetailKV("Mobile", order.phone)
                    DetailKV("Bus Name", order.busName)
                    DetailKV("Seat Number", order.seat)
                    DetailKV("Boarding Stop", order.boardingPoint)
                    DetailKV("Delivery Stop", order.deliveryStop)
                    DetailKV("Bus Arrives", QuickoggViewModel.formatClock(order.arriveAtMillis))
                    DetailKV("Ready By", QuickoggViewModel.formatClock(order.readyByMillis))
                    DetailKV("Payment", order.paymentMethod)
                    DetailKV("Food Subtotal", QuickoggPricing.formatRupees(order.subtotal))
                    DetailKV("Platform Fee", QuickoggPricing.formatRupees(order.platformFee))
                    DetailKV("Delivery Charge", QuickoggPricing.formatRupees(order.deliveryCharge))
                    DetailKV("Final Total", QuickoggPricing.formatRupees(order.total))
                    if (order.notes.isNotBlank()) DetailKV("Note", order.notes)
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onBackHome,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_back_home"),
            ) {
                Text("Back to Home", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun DetailKV(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = key,
            style = MaterialTheme.typography.bodySmall,
            color = QuickoggColors.current.muted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
