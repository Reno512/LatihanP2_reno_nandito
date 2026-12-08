package com.latihan.mobilelanjut.checkout.data

import com.latihan.mobilelanjut.checkout.domain.CheckoutSummary
import com.latihan.mobilelanjut.checkout.domain.OrderItem
import com.latihan.mobilelanjut.checkout.domain.OrderRepository

data class CheckoutRawData(
    val subTotalIdr: Long,
    val promoCutIdr: Long,
    val grandTotalIdr: Long
)

fun CheckoutRawData.toSummary() = CheckoutSummary(subTotalIdr, promoCutIdr, grandTotalIdr)

class OrderRepositoryImpl : OrderRepository {
    override fun submitOrder(items: List<OrderItem>, promoCode: String?): CheckoutSummary {
        val subtotal = items.sumOf { it.price * it.qty }
        val cut = if (promoCode == "RENO20") (subtotal * 20) / 100 else 0L
        return CheckoutRawData(subtotal, cut, subtotal - cut).toSummary()
    }
}
