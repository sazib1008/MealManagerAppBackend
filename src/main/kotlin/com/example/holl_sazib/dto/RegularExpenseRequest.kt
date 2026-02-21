package com.example.holl_sazib.dto

import java.math.BigDecimal
import java.time.LocalDate

data class RegularExpenseRequest(
    val date: LocalDate? = null,
    val lunchCostPerPerson: BigDecimal? = null,
    val dinnerCostPerPerson: BigDecimal? = null
)