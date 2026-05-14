package com.ksheerasagara.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.ksheerasagara.app.data.local.dao.CowDao
import com.ksheerasagara.app.data.local.dao.ExpenseDao
import com.ksheerasagara.app.data.local.dao.IncomeDao
import com.ksheerasagara.app.data.local.entities.Cow
import com.ksheerasagara.app.data.local.entities.ExpenseCategory
import com.ksheerasagara.app.data.local.entities.ExpenseEntry
import com.ksheerasagara.app.data.local.entities.IncomeEntry
import com.ksheerasagara.app.data.local.entities.MilkSlip

class Converters {
    @TypeConverter fun toCategory(value: String): ExpenseCategory = ExpenseCategory.valueOf(value)
    @TypeConverter fun fromCategory(value: ExpenseCategory): String = value.name
}

@Database(
    entities = [Cow::class, IncomeEntry::class, ExpenseEntry::class, MilkSlip::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cowDao(): CowDao
    abstract fun incomeDao(): IncomeDao
    abstract fun expenseDao(): ExpenseDao
}
