// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.domain.usecase

import com.bizconnect.domain.model.PriceQuote
import kotlin.math.roundToInt

/**
 * One price formula for the whole app (used to be repeated in CheckoutScreen and RequestConfirmedScreen):
 * service fee 5% of the package price, then VAT 15% on price + fee.
 * Example: 450 → fee 23, VAT 71, total 544.
 */
object PriceCalculator {
    const val FEE_RATE = 0.05
    const val VAT_RATE = 0.15

    fun quote(price: Int): PriceQuote {
        val fee = (price * FEE_RATE).roundToInt()
        val vat = ((price + fee) * VAT_RATE).roundToInt()
        return PriceQuote(price = price, fee = fee, vat = vat, total = price + fee + vat)
    }
}
