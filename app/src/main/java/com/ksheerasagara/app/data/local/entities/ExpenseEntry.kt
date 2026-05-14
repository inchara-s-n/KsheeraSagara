package com.ksheerasagara.app.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class ExpenseCategory { FODDER, MEDICAL, LABOR, ELECTRICITY, MAINTENANCE, OTHER }

@Entity(
    tableName = "expense_entries",
    foreignKeys = [ForeignKey(
        entity = Cow::class,
        parentColumns = ["cowId"],
        childColumns = ["cowId"],
        onDelete = ForeignKey.SET_NULL
    )],
    indices = [Index("cowId"), Index("date"), Index("category")]
)
data class ExpenseEntry(
    @PrimaryKey(autoGenerate = true) val expenseId: Long = 0,
    val cowId: Long?,
    val date: Long,
    val category: ExpenseCategory,
    val amount: Double,
    val description: String,
    val quantity: Double = 0.0,
    val unit: String = "",
    val unitPrice: Double = 0.0,
    val receiptImagePath: String? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
