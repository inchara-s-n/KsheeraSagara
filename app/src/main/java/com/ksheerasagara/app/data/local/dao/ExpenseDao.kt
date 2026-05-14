package com.ksheerasagara.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ksheerasagara.app.data.local.entities.ExpenseCategory
import com.ksheerasagara.app.data.local.entities.ExpenseEntry
import kotlinx.coroutines.flow.Flow

data class CategoryTotal(val category: ExpenseCategory, val total: Double)

@Dao
interface ExpenseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(expense: ExpenseEntry): Long
    @Update suspend fun update(expense: ExpenseEntry)
    @Delete suspend fun delete(expense: ExpenseEntry)

    @Query("SELECT * FROM expense_entries ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntry>>

    @Query("SELECT * FROM expense_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<ExpenseEntry>>

    @Query("SELECT * FROM expense_entries WHERE category = :category ORDER BY date DESC")
    fun getExpensesByCategory(category: ExpenseCategory): Flow<List<ExpenseEntry>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expense_entries WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getTotalForRange(startDate: Long, endDate: Long): Double

    @Query("SELECT category, COALESCE(SUM(amount), 0) as total FROM expense_entries WHERE date BETWEEN :startDate AND :endDate GROUP BY category")
    suspend fun getCategoryTotalsForRange(startDate: Long, endDate: Long): List<CategoryTotal>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expense_entries WHERE cowId = :cowId AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalByCow(cowId: Long, startDate: Long, endDate: Long): Double
}
