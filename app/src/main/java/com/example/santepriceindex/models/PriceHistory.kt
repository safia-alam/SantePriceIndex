package com.example.santepriceindex.models

data class PriceHistory(
    val commodity: String = "",
    val prices: List<Double> = emptyList(),
    val dates: List<String> = emptyList()
)
