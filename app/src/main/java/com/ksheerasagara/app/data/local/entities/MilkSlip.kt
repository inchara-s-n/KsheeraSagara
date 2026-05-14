package com.ksheerasagara.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "milk_slips")
data class MilkSlip(
    @PrimaryKey(autoGenerate = true) val slipId: Long = 0,
    val date: Long,
    val totalLiters: Double,
    val avgFat: Double,
    val avgSNF: Double,
    val totalPayment: Double,
    val slipImagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
