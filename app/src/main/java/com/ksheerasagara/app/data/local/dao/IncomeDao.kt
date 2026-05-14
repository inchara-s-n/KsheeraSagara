package com.ksheerasagara.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ksheerasagara.app.data.local.entities.IncomeEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(income: IncomeEntry): Long
    @Update suspend fun update(income: IncomeEntry)
    @Delete suspend fun delete(income: IncomeEntry)

    @Query("SELECT * FROM income_entries ORDER BY date DESC")
    fun getAllIncomes(): Flow<List<IncomeEntry>>

    @Query("SELECT * FROM income_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getIncomeByDateRange(startDate: Long, endDate: Long): Flow<List<IncomeEntry>>

    @Query("SELECT * FROM income_entries WHERE cowId = :cowId ORDER BY date DESC")
    fun getIncomeByCow(cowId: Long): Flow<List<IncomeEntry>>

    @Query("SELECT COALESCE(SUM(totalAmount), 0) FROM income_entries WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getTotalForRange(startDate: Long, endDate: Long): Double

    @Query("SELECT COALESCE(SUM(liters), 0) FROM income_entries WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getTotalLitersForRange(startDate: Long, endDate: Long): Double

    @Query("SELECT COALESCE(SUM(totalAmount), 0) FROM income_entries WHERE cowId = :cowId AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalByCow(cowId: Long, startDate: Long, endDate: Long): Double

    @Query("SELECT COALESCE(SUM(liters), 0) FROM income_entries WHERE cowId = :cowId AND date BETWEEN :startDate AND :endDate")
    suspend fun getLitersByCow(cowId: Long, startDate: Long, endDate: Long): Double
}
