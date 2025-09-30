package com.dizon.taiwanexpenses.data.dao

import androidx.room.*
import com.dizon.taiwanexpenses.data.model.WeeklyBudget
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface WeeklyBudgetDao {
    @Query("SELECT * FROM weekly_budgets WHERE month = :month AND weekNumber = :weekNumber")
    fun getBudgetForWeek(month: LocalDate, weekNumber: Int): Flow<WeeklyBudget?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: WeeklyBudget)

    @Delete
    suspend fun deleteBudget(budget: WeeklyBudget)

    @Update
    suspend fun updateBudget(budget: WeeklyBudget)
} 