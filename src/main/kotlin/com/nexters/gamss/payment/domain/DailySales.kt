package com.nexters.gamss.payment.domain

import java.time.LocalDate

data class DailySales(
    val date: LocalDate,
    val tally: SalesTally,
)
