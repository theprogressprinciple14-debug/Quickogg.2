package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppScreen
import com.example.data.CartState
import com.example.data.CustomerProfile
import com.example.data.DeliveryZone
import com.example.data.EligibilityResult
import com.example.data.FoodItem
import com.example.data.OrderItem
import com.example.data.OrderRecord
import com.example.data.OrderRepository
import com.example.data.PricingBreakdown
import com.example.data.QuickoggCatalog
import com.example.data.QuickoggDatabase
import com.example.data.QuickoggPreferences
import com.example.data.QuickoggPricing
import com.example.data.Restaurant
import com.example.data.TripInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.random.Random

data class CartConflict(
    val food: FoodItem,
    val qty: Int,
)

data class QuickoggUiState(
    val screen: AppScreen = AppScreen.SPLASH,
    val backStack: List<AppScreen> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val selectedRestaurantId: String? = null,
    val selectedMenuCategory: String = "All",
    val selectedFoodId: String? = null,
    val detailQty: Int = 1,
    val selectedOrderId: String? = null,
    val cart: CartState = CartState(),
    val trip: TripInfo = TripInfo(),
    val profile: CustomerProfile = CustomerProfile(),
    val tripErrors: Map<String, String> = emptyMap(),
    val detailErrors: Map<String, String> = emptyMap(),
    val cartConflict: CartConflict? = null,
    val toastMessage: String? = null,
    val isPlacingOrder: Boolean = false,
    val nowMillis: Long = System.currentTimeMillis(),
)

class QuickoggViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = QuickoggPreferences(application)
    private val database = QuickoggDatabase.getInstance(application)
    private val orderRepository = OrderRepository(database.orderDao())

    private val _uiState = MutableStateFlow(QuickoggUiState())
    val uiState: StateFlow<QuickoggUiState> = _uiState.asStateFlow()

    val orders: StateFlow<List<OrderRecord>> = orderRepository.orders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    init {
        viewModelScope.launch {
            preferences.cartFlow.collect { savedCart ->
                _uiState.update { it.copy(cart = savedCart) }
            }
        }
        viewModelScope.launch {
            preferences.tripFlow.collect { savedTrip ->
                _uiState.update { current ->
                    current.copy(
                        trip = savedTrip,
                        profile = if (savedTrip.busName.isNotBlank() && current.profile.busName.isBlank()) {
                            current.profile.copy(busName = savedTrip.busName)
                        } else {
                            current.profile
                        },
                    )
                }
            }
        }
        viewModelScope.launch {
            preferences.profileFlow.collect { savedProfile ->
                _uiState.update { current ->
                    current.copy(
                        profile = current.profile.copy(
                            name = savedProfile.name.ifBlank { current.profile.name },
                            phone = savedProfile.phone.ifBlank { current.profile.phone },
                            busName = savedProfile.busName.ifBlank { current.profile.busName },
                        ),
                    )
                }
            }
        }
        viewModelScope.launch {
            delay(1500)
            _uiState.update { current ->
                if (current.screen == AppScreen.SPLASH) current.copy(screen = AppScreen.HOME) else current
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(15_000)
                _uiState.update { it.copy(nowMillis = System.currentTimeMillis()) }
            }
        }
    }

    fun navigateTo(screen: AppScreen, transform: (QuickoggUiState) -> QuickoggUiState = { it }) {
        _uiState.update { current ->
            val updated = transform(current)
            updated.copy(
                backStack = current.backStack + current.screen,
                screen = screen,
            )
        }
    }

    fun selectTab(screen: AppScreen) {
        _uiState.update { current ->
            current.copy(
                screen = screen,
                backStack = emptyList(),
                searchQuery = if (screen == AppScreen.HOME) current.searchQuery else "",
            )
        }
    }

    fun goBack() {
        _uiState.update { current ->
            if (current.backStack.isEmpty()) {
                if (current.screen != AppScreen.HOME) {
                    current.copy(screen = AppScreen.HOME)
                } else {
                    current
                }
            } else {
                val previous = current.backStack.last()
                current.copy(
                    screen = previous,
                    backStack = current.backStack.dropLast(1),
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openCategory(category: String) {
        navigateTo(AppScreen.CATEGORY_LIST) { it.copy(selectedCategory = category) }
    }

    fun openRestaurant(restaurantId: String) {
        navigateTo(AppScreen.RESTAURANT_MENU) {
            it.copy(
                selectedRestaurantId = restaurantId,
                selectedMenuCategory = "All",
            )
        }
    }

    fun selectMenuCategory(category: String) {
        _uiState.update { it.copy(selectedMenuCategory = category) }
    }

    fun openFoodDetail(foodId: String) {
        navigateTo(AppScreen.FOOD_DETAIL) {
            it.copy(selectedFoodId = foodId, detailQty = 1)
        }
    }

    fun setDetailQty(qty: Int) {
        _uiState.update { it.copy(detailQty = qty.coerceIn(1, 20)) }
    }

    fun openOrderTracking(orderId: String) {
        navigateTo(AppScreen.CONFIRM) { it.copy(selectedOrderId = orderId) }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    // ---- Trip & Restaurant Eligibility Rules ----
    fun tripReady(trip: TripInfo = _uiState.value.trip): Boolean {
        val route = QuickoggCatalog.ROUTES[trip.routeId] ?: return false
        return route.stops.contains(trip.stop) &&
            trip.busName.trim().isNotEmpty() &&
            trip.arriveAtMillis > 0L
    }

    fun zoneFor(restaurant: Restaurant?, stop: String, routeId: String): DeliveryZone? {
        if (restaurant == null) return null
        val route = QuickoggCatalog.ROUTES[routeId] ?: return null
        if (!route.stops.contains(restaurant.loc) || !route.stops.contains(stop)) return null
        if (restaurant.prepMin <= 0) return null
        val zone = restaurant.zones[stop] ?: return null
        if (zone.travelMin < 0 || zone.travelMin > QuickoggPricing.MAX_ZONE_MIN) return null
        if (stop != restaurant.loc) return null // Same-stop delivery rule preserved from original app
        return zone
    }

    fun checkEligibility(
        restaurant: Restaurant?,
        trip: TripInfo = _uiState.value.trip,
        nowMillis: Long = _uiState.value.nowMillis,
    ): EligibilityResult {
        if (restaurant == null) {
            return EligibilityResult(false, "NOT_FOUND", "Restaurant not found.")
        }
        if (!tripReady(trip)) {
            return EligibilityResult(
                false,
                "NO_TRIP",
                "Set your bus, delivery stop and arrival time before checkout.",
            )
        }
        if (trip.arriveAtMillis <= nowMillis) {
            return EligibilityResult(
                false,
                "BUS_PASSED",
                "Your bus time at ${trip.stop} has passed. Update your trip.",
            )
        }
        val zone = zoneFor(restaurant, trip.stop, trip.routeId)
            ?: return EligibilityResult(
                false,
                "NOT_SERVED",
                "${restaurant.name} does not deliver to ${trip.stop}.",
            )
        if (!restaurant.open) {
            return EligibilityResult(false, "CLOSED", "${restaurant.name} is closed right now.")
        }
        val totalNeededMin = restaurant.prepMin + zone.travelMin + QuickoggPricing.SAFETY_MIN
        if (nowMillis + totalNeededMin * 60_000L > trip.arriveAtMillis) {
            return EligibilityResult(
                false,
                "TOO_LATE",
                "Not enough time: ${restaurant.name} needs $totalNeededMin minutes and your bus reaches ${trip.stop} at ${formatClock(trip.arriveAtMillis)}. The bus will not wait.",
            )
        }
        return EligibilityResult(true, "OK", "Available for ${trip.stop}", zone)
    }

    /**
     * When trip is NOT set yet: show registered restaurants so customers can browse immediately without login/blocking.
     * When trip IS set: strictly show ONLY restaurants that can serve the selected delivery stop within required time.
     */
    fun visibleRestaurants(state: QuickoggUiState = _uiState.value): List<Restaurant> {
        return if (!tripReady(state.trip)) {
            QuickoggCatalog.RESTAURANTS.filter { it.loc.isNotBlank() && it.prepMin > 0 }
        } else {
            QuickoggCatalog.RESTAURANTS.filter {
                val code = checkEligibility(it, state.trip, state.nowMillis).code
                code == "OK" || code == "CLOSED"
            }
        }
    }

    fun visibleFoods(state: QuickoggUiState = _uiState.value): List<FoodItem> {
        val visibleIds = visibleRestaurants(state).map { it.id }.toSet()
        return QuickoggCatalog.FOODS.filter { it.rid in visibleIds }
    }

    fun cartSubtotal(cart: CartState = _uiState.value.cart): Int {
        return cart.lines.entries.sumOf { (id, qty) ->
            val food = QuickoggCatalog.foodById(id)
            if (food != null) food.price * qty else 0
        }
    }

    fun cartPricing(cart: CartState = _uiState.value.cart): PricingBreakdown {
        return QuickoggPricing.calculate(cartSubtotal(cart))
    }

    fun cartBlockReason(state: QuickoggUiState = _uiState.value): String? {
        if (state.cart.isEmpty) return "Your cart is empty."
        val restaurant = QuickoggCatalog.restaurantById(state.cart.restaurantId)
        val eligibility = checkEligibility(restaurant, state.trip, state.nowMillis)
        if (!eligibility.ok) return eligibility.message
        val unavailable = state.cart.lines.keys.map { QuickoggCatalog.foodById(it) }.firstOrNull {
            it == null || it.rid != state.cart.restaurantId || !it.avail
        }
        if (unavailable != null) return "${unavailable.name} is not available. Remove it to continue."
        return null
    }

    fun saveTrip(routeId: String, busName: String, stop: String, timeHhMm: String) {
        val errors = mutableMapOf<String, String>()
        val trimmedBus = busName.trim()
        val route = QuickoggCatalog.ROUTES[routeId]
        val arriveAt = arrivalFromHhMm(timeHhMm)

        if (trimmedBus.isEmpty()) errors["bus"] = "Enter the bus name"
        if (route == null || !route.stops.contains(stop)) errors["stop"] = "Select your delivery stop"
        if (arriveAt == 0L) errors["time"] = "Enter a valid time within the next 12 hours"

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(tripErrors = errors) }
            return
        }

        val newTrip = TripInfo(
            routeId = routeId,
            busName = trimmedBus,
            stop = stop,
            arriveAtMillis = arriveAt,
        )
        _uiState.update { current ->
            current.copy(
                trip = newTrip,
                profile = current.profile.copy(busName = trimmedBus),
                tripErrors = emptyMap(),
                toastMessage = "Showing restaurants for $stop",
            )
        }
        viewModelScope.launch {
            preferences.saveTrip(newTrip)
            preferences.saveProfile(_uiState.value.profile)
        }
        goBack()
    }

    fun clearTrip() {
        val empty = TripInfo()
        _uiState.update { it.copy(trip = empty, toastMessage = "Trip cleared") }
        viewModelScope.launch { preferences.saveTrip(empty) }
    }

    // ---- Cart Operations (Single-Restaurant Restriction Preserved) ----
    fun addToCart(food: FoodItem, qty: Int, bypassConflict: Boolean = false): Boolean {
        val state = _uiState.value
        val restaurant = QuickoggCatalog.restaurantById(food.rid) ?: return false
        if (!restaurant.open) {
            showToast("${restaurant.name} is closed right now.")
            return false
        }
        if (!food.avail) {
            showToast("Sold out")
            return false
        }
        // Only hard-block adding when a trip is ALREADY set and invalid for this restaurant
        if (tripReady(state.trip)) {
            val eligibility = checkEligibility(restaurant, state.trip, state.nowMillis)
            if (!eligibility.ok) {
                showToast(eligibility.message)
                return false
            }
        }
        if (!bypassConflict && state.cart.restaurantId != null && state.cart.restaurantId != food.rid && !state.cart.isEmpty) {
            _uiState.update { it.copy(cartConflict = CartConflict(food, qty)) }
            return false
        }
        val newLines = if (bypassConflict) {
            mapOf(food.id to qty)
        } else {
            val mutable = state.cart.lines.toMutableMap()
            mutable[food.id] = (mutable[food.id] ?: 0) + qty
            mutable
        }
        val newCart = CartState(restaurantId = food.rid, lines = newLines)
        _uiState.update {
            it.copy(
                cart = newCart,
                cartConflict = null,
                toastMessage = "Added ${food.name} to cart",
            )
        }
        viewModelScope.launch { preferences.saveCart(newCart) }
        return true
    }

    fun resolveConflictClearAndAdd() {
        val conflict = _uiState.value.cartConflict ?: return
        addToCart(conflict.food, conflict.qty, bypassConflict = true)
    }

    fun dismissConflict() {
        _uiState.update { it.copy(cartConflict = null) }
    }

    fun updateCartQty(foodId: String, newQty: Int) {
        val state = _uiState.value
        val mutable = state.cart.lines.toMutableMap()
        if (newQty <= 0) {
            mutable.remove(foodId)
        } else {
            mutable[foodId] = newQty.coerceAtMost(30)
        }
        val newCart = if (mutable.isEmpty()) CartState() else state.cart.copy(lines = mutable)
        _uiState.update { it.copy(cart = newCart) }
        viewModelScope.launch { preferences.saveCart(newCart) }
    }

    fun clearCart() {
        val empty = CartState()
        _uiState.update { it.copy(cart = empty, toastMessage = "Cart cleared") }
        viewModelScope.launch { preferences.saveCart(empty) }
    }

    // ---- Order Details & Profile ----
    fun updateProfileDraft(
        name: String? = null,
        phone: String? = null,
        busName: String? = null,
        seat: String? = null,
        boardingPoint: String? = null,
        notes: String? = null,
    ) {
        _uiState.update { current ->
            val p = current.profile
            current.copy(
                profile = p.copy(
                    name = name ?: p.name,
                    phone = phone ?: p.phone,
                    busName = busName ?: p.busName,
                    seat = seat ?: p.seat,
                    boardingPoint = boardingPoint ?: p.boardingPoint,
                    notes = notes ?: p.notes,
                ),
            )
        }
    }

    fun saveProfileFromScreen() {
        val p = _uiState.value.profile
        viewModelScope.launch {
            preferences.saveProfile(p)
        }
        showToast("Saved on this phone")
    }

    fun validateAndProceedToPayment() {
        val state = _uiState.value
        val block = cartBlockReason(state)
        if (block != null) {
            showToast(block)
            navigateTo(AppScreen.CART)
            return
        }
        val errors = mutableMapOf<String, String>()
        val p = state.profile
        if (p.name.trim().length < 2) errors["name"] = "Enter your name"
        if (!Regex("^[6-9]\\d{9}$").matches(p.phone.trim())) {
            errors["phone"] = "Enter a valid 10-digit mobile number"
        }
        if (p.seat.trim().isEmpty()) errors["seat"] = "Enter your seat number"
        if (p.boardingPoint.trim().isEmpty()) errors["board"] = "Enter your boarding stop"

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(detailErrors = errors) }
            return
        }
        _uiState.update { it.copy(detailErrors = emptyMap()) }
        navigateTo(AppScreen.PAYMENT)
    }

    // ---- COD-Only Order Placement ----
    fun placeCashOnDeliveryOrder() {
        val state = _uiState.value
        if (state.isPlacingOrder) return
        val block = cartBlockReason(state)
        if (block != null) {
            showToast(block)
            return
        }
        val restaurant = QuickoggCatalog.restaurantById(state.cart.restaurantId) ?: return
        val zone = zoneFor(restaurant, state.trip.stop, state.trip.routeId) ?: return
        val pricing = cartPricing(state.cart)
        val items = state.cart.lines.entries.mapNotNull { (id, qty) ->
            QuickoggCatalog.foodById(id)?.let { food ->
                OrderItem(id = food.id, name = food.name, qty = qty, price = food.price)
            }
        }
        val now = System.currentTimeMillis()
        val oid = generateOrderId(now)
        val readyBy = state.trip.arriveAtMillis - (zone.travelMin + QuickoggPricing.SAFETY_MIN) * 60_000L

        val order = OrderRecord(
            oid = oid,
            restaurantId = restaurant.id,
            restaurantName = restaurant.name,
            items = items,
            subtotal = pricing.subtotal,
            platformFee = pricing.platformFee,
            deliveryCharge = pricing.deliveryCharge,
            total = pricing.finalTotal,
            customerName = state.profile.name.trim(),
            phone = state.profile.phone.trim(),
            busName = state.trip.busName.trim(),
            seat = state.profile.seat.trim(),
            boardingPoint = state.profile.boardingPoint.trim(),
            deliveryStop = state.trip.stop,
            routeId = state.trip.routeId,
            prepMin = restaurant.prepMin,
            travelMin = zone.travelMin,
            arriveAtMillis = state.trip.arriveAtMillis,
            readyByMillis = readyBy,
            notes = state.profile.notes.trim(),
            paymentMethod = "Cash on Delivery",
            status = "Pending",
            createdAtMillis = now,
        )

        _uiState.update { it.copy(isPlacingOrder = true) }
        viewModelScope.launch {
            orderRepository.saveOrder(order)
            preferences.saveProfile(state.profile)
            preferences.saveCart(CartState())
            _uiState.update {
                it.copy(
                    isPlacingOrder = false,
                    cart = CartState(),
                    selectedOrderId = oid,
                    backStack = emptyList(),
                    screen = AppScreen.CONFIRM,
                )
            }
        }
    }

    companion object {
        private val indiaTz = TimeZone.getTimeZone("Asia/Kolkata")

        fun formatClock(millis: Long): String {
            if (millis <= 0L) return ""
            val fmt = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply { timeZone = indiaTz }
            return fmt.format(Date(millis))
        }

        fun formatHhMm(millis: Long): String {
            if (millis <= 0L) return ""
            val fmt = SimpleDateFormat("HH:mm", Locale.ENGLISH).apply { timeZone = indiaTz }
            return fmt.format(Date(millis))
        }

        fun formatWhen(millis: Long): String {
            val fmt = SimpleDateFormat("d MMM, h:mm a", Locale.ENGLISH).apply { timeZone = indiaTz }
            return fmt.format(Date(millis))
        }

        fun arrivalFromHhMm(timeStr: String): Long {
            val match = Regex("^(\\d{2}):(\\d{2})$").matchEntire(timeStr.trim()) ?: return 0L
            val hh = match.groupValues[1].toIntOrNull() ?: return 0L
            val mm = match.groupValues[2].toIntOrNull() ?: return 0L
            if (hh !in 0..23 || mm !in 0..59) return 0L

            val nowMinutes = System.currentTimeMillis() / 60_000L
            val indiaMinutesOfDay = ((nowMinutes + 330L) % 1440L).toInt()
            val targetMinutesOfDay = hh * 60 + mm
            val diff = (targetMinutesOfDay - indiaMinutesOfDay + 1440) % 1440
            return if (diff in 1..QuickoggPricing.MAX_AHEAD_MIN) {
                (nowMinutes + diff) * 60_000L
            } else {
                0L
            }
        }

        private fun generateOrderId(nowMillis: Long): String {
            val fmt = SimpleDateFormat("yyMMdd", Locale.ENGLISH).apply { timeZone = indiaTz }
            val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
            val suffix = (1..4).map { chars[Random.nextInt(chars.length)] }.joinToString("")
            return "QG${fmt.format(Date(nowMillis))}-$suffix"
        }
    }
}
