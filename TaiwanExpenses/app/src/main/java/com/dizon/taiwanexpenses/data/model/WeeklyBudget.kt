package com.dizon.taiwanexpenses.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "weekly_budgets")
data class WeeklyBudget(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val weekNumber: Int, // 1-4 representing the week in the month
    val month: LocalDate // Store the first day of the month
) 