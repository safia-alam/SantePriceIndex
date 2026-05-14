package com.example.santepriceindex.utils

object PricingCalculator {

    data class PricingResult(
        val totalCost: Double,
        val costPerUnit: Double,
        val recommendedPrice: Double,
        val expectedProfit: Double
    )

    fun calculate(
        mandiPrice: Double,
        quantity: Double,
        totalTransportCost: Double,
        wastePercent: Double,
        profitPercent: Double
    ): PricingResult {
        val transportPerUnit = if (quantity > 0) totalTransportCost / quantity else 0.0
        val wasteCost = mandiPrice * (wastePercent / 100.0)
        val costPrice = mandiPrice + transportPerUnit + wasteCost
        val totalCost = costPrice * quantity
        val recommendedPrice = costPrice * (1 + profitPercent / 100.0)
        val netProfit = (recommendedPrice - costPrice) * quantity

        return PricingResult(
            totalCost = totalCost,
            costPerUnit = costPrice,
            recommendedPrice = recommendedPrice,
            expectedProfit = netProfit
        )
    }
}
