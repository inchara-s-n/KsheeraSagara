package com.ksheerasagara.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ksheerasagara.app.data.local.entities.Cow
import kotlinx.coroutines.flow.Flow

@Dao
interface CowDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(cow: Cow): Long
    @Update suspend fun update(cow: Cow)
    @Delete suspend fun delete(cow: Cow)

    @Query("SELECT * FROM cows ORDER BY cowName ASC")
    fun getAllCows(): Flow<List<Cow>>

    @Query("SELECT * FROM cows WHERE isActive = 1 ORDER BY cowName ASC")
    fun getActiveCows(): Flow<List<Cow>>

    @Query("SELECT * FROM cows WHERE cowId = :id")
    fun getCowById(id: Long): Flow<Cow?>

    @Query("SELECT COUNT(*) FROM cows WHERE isActive = 1")
    fun getActiveCowCount(): Flow<Int>
}
