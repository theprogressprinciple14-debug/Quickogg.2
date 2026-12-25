package com.example.data

import androidx.annotation.DrawableRes

data class RouteInfo(
    val id: String,
    val name: String,
    val stops: List<String>,
)

data class DeliveryZone(
    val travelMin: Int,
)

data class Restaurant(
    val id: String,
    val name: String,
    val hindiName: String = "",
    val rating: String,
    val reviews: String,
    @DrawableRes val imageRes: Int,
    val open: Boolean = true,
    val loc: String = "",
    val prepMin: Int = 0,
    val zones: Map<String, DeliveryZone> = emptyMap(),
    val isPureVeg: Boolean = true,
    val isSample: Boolean = false,
    val stopNote: String = "",
)

data class FoodCategory(
    val id: String,
    val label: String,
    val hindiLabel: String = "",
    @DrawableRes val imageRes: Int,
)

data class FoodItem(
    val id: String,
    val rid: String,
    val name: String,
    val hindiName: String = "",
    val desc: String,
    val price: Int,
    val unitLabel: String = "",
    val cat: String,
    @DrawableRes val imageRes: Int,
    val avail: Boolean = true,
    val best: Boolean = false,
    val manualCheckNote: String? = null,
)

data class TripInfo(
    val routeId: String = "raxaul-patna",
    val busName: String = "",
    val stop: String = "",
    val arriveAtMillis: Long = 0L,
)

data class CustomerProfile(
    val name: String = "",
    val phone: String = "",
    val busName: String = "",
    val seat: String = "",
    val boardingPoint: String = "",
    val notes: String = "",
)

data class CartState(
    val restaurantId: String? = null,
    val lines: Map<String, Int> = emptyMap(),
) {
    val itemCount: Int get() = lines.values.sum()
    val isEmpty: Boolean get() = lines.isEmpty()
}

data class PricingBreakdown(
    val subtotal: Int,
    val platformFee: Int,
    val deliveryCharge: Int,
    val finalTotal: Int,
)

data class EligibilityResult(
    val ok: Boolean,
    val code: String,
    val message: String,
    val zone: DeliveryZone? = null,
)

data class OrderItem(
    val id: String,
    val name: String,
    val qty: Int,
    val price: Int,
)

data class OrderRecord(
    val oid: String,
    val restaurantId: String,
    val restaurantName: String,
    val items: List<OrderItem>,
    val subtotal: Int,
    val platformFee: Int,
    val deliveryCharge: Int,
    val total: Int,
    val customerName: String,
    val phone: String,
    val busName: String,
    val seat: String,
    val boardingPoint: String,
    val deliveryStop: String,
    val routeId: String,
    val prepMin: Int,
    val travelMin: Int,
    val arriveAtMillis: Long,
    val readyByMillis: Long,
    val notes: String,
    val paymentMethod: String = "Cash on Delivery",
    val status: String = "Pending",
    val createdAtMillis: Long,
)

enum class AppScreen {
    SPLASH,
    HOME,
    CATEGORIES,
    CATEGORY_LIST,
    RESTAURANTS,
    RESTAURANT_MENU,
    FOOD_DETAIL,
    CART,
    TRIP,
    DETAILS,
    PAYMENT,
    CONFIRM,
    ORDERS,
    PROFILE,
}
