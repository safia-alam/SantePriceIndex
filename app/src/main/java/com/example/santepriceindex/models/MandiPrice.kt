package com.example.santepriceindex.models

data class MandiPrice(
    val id: String = "",
    val commodity: String = "",
    val mandiPrice: Double = 0.0,
    val unit: String = "per kg",
    val lastUpdated: String = "",
    val trend: String = "stable" // "up", "down", "stable"
)
