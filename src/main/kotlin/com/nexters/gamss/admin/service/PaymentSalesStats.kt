package com.nexters.gamss.admin.service

import com.nexters.gamss.payment.domain.DailySales
import com.nexters.gamss.payment.domain.ProductSales
import com.nexters.gamss.payment.domain.SalesTally

data class PaymentSalesStats(
    val total: SalesTally,
    val products: List<ProductSales>,
    val daily: List<DailySales>,
)
