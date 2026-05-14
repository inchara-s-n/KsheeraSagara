package com.ksheerasagara.app.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "income_entries",
    foreignKeys = [ForeignKey(
        entity = Cow::class,
        parentColumns = ["cowId"],
        childColumns = ["cowId"],
        onDelete = ForeignKey.SET_NULL
    )],
    indices = [Index("cowId"), Index("date")]
)
data class IncomeEntry(
    @PrimaryKey(autoGenerate = true) val incomeId: Long = 0,
    val cowId: Long?,
    val date: Long,
    val liters: Double,
    val fatPercentage: Double,
    val snfPercentage: Double,
    val pricePerLiter: Double,
    val totalAmount: Double,
    val morningLiters: Double = 0.0,
    val morningFat: Double = 0.0,
    val morningSnf: Double = 0.0,
    val eveningLiters: Double = 0.0,
    val eveningFat: Double = 0.0,
    val eveningSnf: Double = 0.0,
    val slipImagePath: String? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
