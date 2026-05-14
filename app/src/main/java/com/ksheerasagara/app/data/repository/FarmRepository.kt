package com.ksheerasagara.app.data.repository

import com.ksheerasagara.app.data.local.dao.CowDao
import com.ksheerasagara.app.data.local.dao.ExpenseDao
import com.ksheerasagara.app.data.local.dao.IncomeDao
import com.ksheerasagara.app.data.local.entities.Cow
import com.ksheerasagara.app.data.local.entities.ExpenseEntry
import com.ksheerasagara.app.data.local.entities.IncomeEntry
import com.ksheerasagara.app.data.models.CowProfit
import com.ksheerasagara.app.data.models.ProfitSummary
import com.ksheerasagara.app.utils.monthRange
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FarmRepository @Inject constructor(
    private val cowDao: CowDao,
    private val incomeDao: IncomeDao,
    private val expenseDao: ExpenseDao
) {
    val cows = cowDao.getAllCows()
    val activeCows = cowDao.getActiveCows()
    val incomes = incomeDao.getAllIncomes()
    val expenses = expenseDao.getAllExpenses()
    val activeCowCount = cowDao.getActiveCowCount()

    fun cow(id: Long) = cowDao.getCowById(id)
    fun incomesByRange(start: Long, end: Long) = incomeDao.getIncomeByDateRange(start, end)
    fun expensesByRange(start: Long, end: Long) = expenseDao.getExpensesByDateRange(start, end)

    suspend fun saveCow(cow: Cow) = if (cow.cowId == 0L) cowDao.insert(cow) else cowDao.update(cow)
    suspend fun deleteCow(cow: Cow) = cowDao.delete(cow)
    suspend fun saveIncome(entry: IncomeEntry) = if (entry.incomeId == 0L) incomeDao.insert(entry) else incomeDao.update(entry)
    suspend fun deleteIncome(entry: IncomeEntry) = incomeDao.delete(entry)
    suspend fun saveExpense(entry: ExpenseEntry) = if (entry.expenseId == 0L) expenseDao.insert(entry) else expenseDao.update(entry)
    suspend fun deleteExpense(entry: ExpenseEntry) = expenseDao.delete(entry)

    suspend fun summaryForCurrentMonth(): ProfitSummary {
        val (start, end) = monthRange()
        val income = incomeDao.getTotalForRange(start, end)
        val expense = expenseDao.getTotalForRange(start, end)
        val liters = incomeDao.getTotalLitersForRange(start, end)
        val profit = income - expense
        return ProfitSummary(income, expense, profit, liters, if (liters > 0) profit / liters else 0.0, profit > 0)
    }

    suspend fun categoryTotalsCurrentMonth() = monthRange().let { (start, end) ->
        expenseDao.getCategoryTotalsForRange(start, end).associate { it.category to it.total }
    }

    fun dashboardStream(): Flow<DashboardData> = combine(cows, incomes, expenses) { cowList, incomeList, expenseList ->
        val (start, end) = monthRange()
        val monthIncome = incomeList.filter { it.date in start..end }.sumOf { it.totalAmount }
        val monthExpense = expenseList.filter { it.date in start..end }.sumOf { it.amount }
        val monthLiters = incomeList.filter { it.date in start..end }.sumOf { it.liters }
        val todayStart = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        val todayMilk = incomeList.filter { it.date >= todayStart }.sumOf { it.liters }
        val profit = monthIncome - monthExpense
        DashboardData(
            activeCows = cowList.count { it.isActive },
            todayMilk = todayMilk,
            summary = ProfitSummary(monthIncome, monthExpense, profit, monthLiters, if (monthLiters > 0) profit / monthLiters else 0.0, profit > 0),
            recentIncomes = incomeList.take(5),
            recentExpenses = expenseList.take(5)
        )
    }

    fun cowProfitsStream(): Flow<List<CowProfit>> = combine(cows, incomes, expenses) { cowList, incomeList, expenseList ->
        val (start, end) = monthRange()
        cowList.map { cow ->
            val ci = incomeList.filter { it.cowId == cow.cowId && it.date in start..end }
            val ce = expenseList.filter { it.cowId == cow.cowId && it.date in start..end }
            val income = ci.sumOf { it.totalAmount }
            val expense = ce.sumOf { it.amount }
            val liters = ci.sumOf { it.liters }
            CowProfit(cow.cowId, cow.cowName, income, expense, income - expense, liters, if (liters > 0) (income - expense) / liters else 0.0)
        }.sortedByDescending { it.netProfit }
    }
}

data class DashboardData(
    val activeCows: Int = 0,
    val todayMilk: Double = 0.0,
    val summary: ProfitSummary = ProfitSummary(),
    val recentIncomes: List<IncomeEntry> = emptyList(),
    val recentExpenses: List<ExpenseEntry> = emptyList()
)
