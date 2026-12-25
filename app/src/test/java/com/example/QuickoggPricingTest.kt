package com.example

import com.example.data.QuickoggCatalog
import com.example.data.QuickoggPricing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickoggPricingTest {

    @Test
    fun pricing_emptyCart_isZero() {
        val result = QuickoggPricing.calculate(0)
        assertEquals(0, result.subtotal)
        assertEquals(0, result.platformFee)
        assertEquals(0, result.deliveryCharge)
        assertEquals(0, result.finalTotal)
    }

    @Test
    fun pricing_underOrEqual100_uses20PlatformFeeAnd15Delivery() {
        val sixty = QuickoggPricing.calculate(60)
        assertEquals(60, sixty.subtotal)
        assertEquals(20, sixty.platformFee)
        assertEquals(15, sixty.deliveryCharge)
        assertEquals(95, sixty.finalTotal)

        val hundred = QuickoggPricing.calculate(100)
        assertEquals(100, hundred.subtotal)
        assertEquals(20, hundred.platformFee)
        assertEquals(15, hundred.deliveryCharge)
        assertEquals(135, hundred.finalTotal)
    }

    @Test
    fun pricing_above100_uses25PlatformFeeAnd15Delivery() {
        val oneZeroOne = QuickoggPricing.calculate(101)
        assertEquals(101, oneZeroOne.subtotal)
        assertEquals(25, oneZeroOne.platformFee)
        assertEquals(15, oneZeroOne.deliveryCharge)
        assertEquals(141, oneZeroOne.finalTotal)

        val paneerMasala = QuickoggPricing.calculate(160)
        assertEquals(160, paneerMasala.subtotal)
        assertEquals(25, paneerMasala.platformFee)
        assertEquals(15, paneerMasala.deliveryCharge)
        assertEquals(200, paneerMasala.finalTotal)
    }

    @Test
    fun jaiGurudevMenu_hasAll58ItemsAcross10Categories() {
        val items = QuickoggCatalog.FOODS.filter { it.rid == QuickoggCatalog.REST_JAIGURUDEV_ID }
        assertEquals(58, items.size)

        val categories = items.map { it.cat }.toSet()
        assertEquals(QuickoggCatalog.MENU_CATEGORIES.toSet(), categories)

        val counts = items.groupingBy { it.cat }.eachCount()
        assertEquals(7, counts["Fast Food"])
        assertEquals(7, counts["Paratha"])
        assertEquals(3, counts["Roti"])
        assertEquals(4, counts["Rice"])
        assertEquals(4, counts["Dal"])
        assertEquals(6, counts["Cold Drinks"])
        assertEquals(4, counts["Salad"])
        assertEquals(5, counts["Pakoda"])
        assertEquals(9, counts["Paneer"])
        assertEquals(9, counts["Seasonal Vegetables"])

        val flagged = items.filter { it.manualCheckNote != null }
        assertTrue(flagged.size >= 3)
    }
}
