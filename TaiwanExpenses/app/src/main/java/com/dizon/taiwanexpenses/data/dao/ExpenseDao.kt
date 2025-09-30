package com.dizon.taiwanexpenses.data.dao

import androidx.room.*
import com.dizon.taiwanexpenses.data.model.Expense
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE month = :month AND weekNumber = :weekNumber")
    fun getExpensesForWeek(month: LocalDate, weekNumber: Int): Flow<List<Expense>>

    @Query("SELECT SUM(amount) FROM expenses WHERE month = :month AND weekNumber = :weekNumber")
    fun getTotalExpensesForWeek(month: LocalDate, weekNumber: Int): Flow<Double?>

    @Insert
    suspend fun insertExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Update
    suspend fun updateExpense(expense: Expense)
} 