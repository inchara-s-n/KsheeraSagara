package com.ksheerasagara.app.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "cows", indices = [Index(value = ["cowTag"], unique = true)])
data class Cow(
    @PrimaryKey(autoGenerate = true) val cowId: Long = 0,
    val cowName: String,
    val cowTag: String,
    val breed: String,
    val dateOfBirth: Long,
    val purchaseDate: Long,
    val purchaseCost: Double,
    val photoPath: String? = null,
    val notes: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
