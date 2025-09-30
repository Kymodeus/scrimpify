package com.dizon.taiwanexpenses.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

enum class ExpenseCategory {
    CONSUMABLE,
    ESSENTIAL,
    TRANSPORT,
    LIFESTYLE,
    MISC
}

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val description: String,
    val category: ExpenseCategory,
    val date: LocalDate,
    val weekNumber: Int, // 1-4 representing the week in the month
    val month: LocalDate // Store the first day of the month
) 