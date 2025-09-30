package com.dizon.taiwanexpenses.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dizon.taiwanexpenses.data.dao.ExpenseDao
import com.dizon.taiwanexpenses.data.dao.WeeklyBudgetDao
import com.dizon.taiwanexpenses.data.model.Expense
import com.dizon.taiwanexpenses.data.model.WeeklyBudget
import java.time.LocalDate

@Database(
    entities = [Expense::class, WeeklyBudget::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun weeklyBudgetDao(): WeeklyBudgetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "expenses_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class Converters {
    @androidx.room.TypeConverter
    fun fromTimestamp(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it) }
    }

    @androidx.room.TypeConverter
    fun dateToTimestamp(date: LocalDate?): String? {
        return date?.toString()
    }
} 