package com.ksheerasagara.app.ui.screens

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksheerasagara.app.data.local.entities.Cow
import com.ksheerasagara.app.data.local.entities.ExpenseCategory
import com.ksheerasagara.app.data.local.entities.ExpenseEntry
import com.ksheerasagara.app.data.local.entities.IncomeEntry
import com.ksheerasagara.app.data.models.generateSuggestions
import com.ksheerasagara.app.data.preferences.PreferencesRepository
import com.ksheerasagara.app.data.repository.FarmRepository
import com.ksheerasagara.app.utils.ImageStorage
import com.ksheerasagara.app.utils.PdfReportGenerator
import com.ksheerasagara.app.utils.formatMonth
import com.ksheerasagara.app.utils.monthRange
import com.ksheerasagara.app.utils.todayMillis
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FarmViewModel @Inject constructor(
    private val repo: FarmRepository,
    private val imageStorage: ImageStorage,
    private val pdf: PdfReportGenerator,
    val preferencesRepository: PreferencesRepository
) : ViewModel() {
    val dashboard = repo.dashboardStream().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.ksheerasagara.app.data.repository.DashboardData())
    val cows = repo.cows.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val activeCows = repo.activeCows.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val incomes = repo.incomes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val expenses = repo.expenses.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val cowProfits = repo.cowProfitsStream().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val settings = preferencesRepository.settingsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), preferencesRepository.getSettings())
    val analytics = combine(dashboard, cowProfits) { d, c ->
        AnalyticsState(
            d.summary,
            expenses.value.groupBy { it.category }.mapValues { it.value.sumOf { e -> e.amount } },
            c,
            generateSuggestions(d.summary, expenses.value.groupBy { it.category }.mapValues { it.value.sumOf { e -> e.amount } })
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnalyticsState())

    fun saveCow(cow: Cow) = viewModelScope.launch { repo.saveCow(cow) }
    fun deleteCow(cow: Cow) = viewModelScope.launch { imageStorage.delete(cow.photoPath); repo.deleteCow(cow) }
    fun markCowInactive(cow: Cow) = viewModelScope.launch { repo.saveCow(cow.copy(isActive = false)) }
    fun saveIncome(entry: IncomeEntry) = viewModelScope.launch { repo.saveIncome(entry) }
    fun deleteIncome(entry: IncomeEntry) = viewModelScope.launch { imageStorage.delete(entry.slipImagePath); repo.deleteIncome(entry) }
    fun saveExpense(entry: ExpenseEntry) = viewModelScope.launch { repo.saveExpense(entry) }
    fun deleteExpense(entry: ExpenseEntry) = viewModelScope.launch { imageStorage.delete(entry.receiptImagePath); repo.deleteExpense(entry) }
    fun compressImage(context: Context, uri: Uri, prefix: String): String? = imageStorage.compressIntoAppStorage(context, uri, prefix)

    fun saveFarmName(name: String) = preferencesRepository.saveFarmName(name)
    fun saveOwnerName(name: String) = preferencesRepository.saveOwnerName(name)
    fun savePhoneNumber(phone: String) = preferencesRepository.savePhoneNumber(phone)
    fun saveMilkPrice(price: Double) = preferencesRepository.saveMilkPrice(price)

    fun createReport(context: Context, onDone: (String) -> Unit) = viewModelScope.launch {
        val file = pdf.generateMonthlyReport(context, dashboard.value.summary, cowProfits.value, analytics.value.categoryTotals, formatMonth(todayMillis()))
        onDone(file.absolutePath)
    }
}

data class AnalyticsState(
    val summary: com.ksheerasagara.app.data.models.ProfitSummary = com.ksheerasagara.app.data.models.ProfitSummary(),
    val categoryTotals: Map<ExpenseCategory, Double> = emptyMap(),
    val cowProfits: List<com.ksheerasagara.app.data.models.CowProfit> = emptyList(),
    val suggestions: List<com.ksheerasagara.app.data.models.Suggestion> = emptyList()
)


