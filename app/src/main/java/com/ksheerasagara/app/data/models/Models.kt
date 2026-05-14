package com.ksheerasagara.app.data.models

import com.ksheerasagara.app.data.local.entities.ExpenseCategory
import kotlin.math.abs

data class ProfitSummary(
    val income: Double = 0.0,
    val expense: Double = 0.0,
    val profit: Double = 0.0,
    val liters: Double = 0.0,
    val profitPerLiter: Double = 0.0,
    val isProfitable: Boolean = false
)

data class CowProfit(
    val cowId: Long,
    val cowName: String,
    val totalIncome: Double,
    val totalExpense: Double,
    val netProfit: Double,
    val totalLiters: Double,
    val profitPerLiter: Double
)

enum class SuggestionType { ALERT, WARNING, INFO, SUCCESS }

data class Suggestion(
    val type: SuggestionType,
    val title: String,
    val description: String
)

fun generateSuggestions(summary: ProfitSummary, categoryTotals: Map<ExpenseCategory, Double>): List<Suggestion> {
    val suggestions = mutableListOf<Suggestion>()
    if (summary.profit < 0) {
        suggestions += Suggestion(SuggestionType.ALERT, "Running at a loss", "Total loss is ${abs(summary.profit).toRupees()}. Reduce high-cost categories first.")
    }
    val fodderExpense = categoryTotals[ExpenseCategory.FODDER] ?: 0.0
    val fodderPercentage = if (summary.expense > 0) (fodderExpense / summary.expense) * 100 else 0.0
    if (fodderPercentage > 60) {
        suggestions += Suggestion(SuggestionType.WARNING, "High fodder costs", "Fodder is ${fodderPercentage.toInt()}% of expenses. Consider home-grown fodder or bulk buying.")
    }
    if (summary.profitPerLiter in 0.01..5.0) {
        suggestions += Suggestion(SuggestionType.INFO, "Low margin per liter", "Profit per liter is ${summary.profitPerLiter.toRupees()}. Review feed, labor, and medicine costs.")
    }
    if (summary.profit > 0 && suggestions.isEmpty()) {
        suggestions += Suggestion(SuggestionType.SUCCESS, "Healthy month", "Your farm is profitable with ${summary.profitPerLiter.toRupees()} profit per liter.")
    }
    return suggestions
}

fun Double.toRupees(): String = "₹%,.2f".format(this)
