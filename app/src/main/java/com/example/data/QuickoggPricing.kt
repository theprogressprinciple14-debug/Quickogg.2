package com.example.data

/**
 * Exact transparent Quickogg customer pricing rules:
 * - Food subtotal up to ₹100 (inclusive): ₹20 platform fee
 * - Food subtotal above ₹100: ₹25 platform fee
 * - Delivery charge: ₹15 per order
 * - Final Total = Food Subtotal + Platform Fee + Delivery Charge
 */
object QuickoggPricing {
    const val PLATFORM_FEE_THRESHOLD = 100
    const val PLATFORM_FEE_LOW = 20
    const val PLATFORM_FEE_HIGH = 25
    const val DELIVERY_CHARGE = 15

    const val MAX_ZONE_MIN = 30
    const val SAFETY_MIN = 5
    const val MAX_AHEAD_MIN = 720

    fun calculate(subtotal: Int): PricingBreakdown {
        if (subtotal <= 0) {
            return PricingBreakdown(
                subtotal = 0,
                platformFee = 0,
                deliveryCharge = 0,
                finalTotal = 0,
            )
        }
        val platformFee = if (subtotal <= PLATFORM_FEE_THRESHOLD) {
            PLATFORM_FEE_LOW
        } else {
            PLATFORM_FEE_HIGH
        }
        val delivery = DELIVERY_CHARGE
        return PricingBreakdown(
            subtotal = subtotal,
            platformFee = platformFee,
            deliveryCharge = delivery,
            finalTotal = subtotal + platformFee + delivery,
        )
    }

    fun formatRupees(amount: Int): String = "₹$amount"
}
