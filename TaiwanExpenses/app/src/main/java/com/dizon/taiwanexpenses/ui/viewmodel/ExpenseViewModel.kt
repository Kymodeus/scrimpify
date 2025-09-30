package com.dizon.taiwanexpenses.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dizon.taiwanexpenses.data.AppDatabase
import com.dizon.taiwanexpenses.data.model.Expense
import com.dizon.taiwanexpenses.data.model.ExpenseCategory
import com.dizon.taiwanexpenses.data.model.WeeklyBudget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val expenseDao = database.expenseDao()
    private val weeklyBudgetDao = database.weeklyBudgetDao()

    private val _currentMonth = MutableStateFlow(LocalDate.now().withDayOfMonth(1))
    val currentMonth: StateFlow<LocalDate> = _currentMonth.asStateFlow()

    private val _currentWeek = MutableStateFlow(1)
    val currentWeek: StateFlow<Int> = _currentWeek.asStateFlow()

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    private val _weeklyBudget = MutableStateFlow<WeeklyBudget?>(null)
    val weeklyBudget: StateFlow<WeeklyBudget?> = _weeklyBudget.asStateFlow()

    private val _totalExpenses = MutableStateFlow(0.0)
    val totalExpenses: StateFlow<Double> = _totalExpenses.asStateFlow()

    init {
        loadCurrentWeekData()
    }

    private fun loadCurrentWeekData() {
        viewModelScope.launch {
            expenseDao.getExpensesForWeek(_currentMonth.value, _currentWeek.value)
                .collect { expenses ->
                    _expenses.value = expenses
                }
        }

        viewModelScope.launch {
            expenseDao.getTotalExpensesForWeek(_currentMonth.value, _currentWeek.value)
                .collect { total ->
                    _totalExpenses.value = total ?: 0.0
                }
        }

        viewModelScope.launch {
            weeklyBudgetDao.getBudgetForWeek(_currentMonth.value, _currentWeek.value)
                .collect { budget ->
                    _weeklyBudget.value = budget
                }
        }
    }

    fun setCurrentWeek(week: Int) {
        if (week in 1..4) {
            _currentWeek.value = week
            loadCurrentWeekData()
        }
    }

    fun setCurrentMonth(date: LocalDate) {
        _currentMonth.value = date.withDayOfMonth(1)
        loadCurrentWeekData()
    }

    fun addExpense(amount: Double, description: String, category: ExpenseCategory) {
        viewModelScope.launch {
            val expense = Expense(
                amount = amount,
                description = description,
                category = category,
                date = LocalDate.now(),
                weekNumber = _currentWeek.value,
                month = _currentMonth.value
            )
            expenseDao.insertExpense(expense)
            loadCurrentWeekData()
        }
    }

    fun setWeeklyBudget(amount: Double) {
        viewModelScope.launch {
            val existingBudget = _weeklyBudget.value
            val budget = if (existingBudget != null) {
                existingBudget.copy(amount = amount)
            } else {
                WeeklyBudget(
                    amount = amount,
                    weekNumber = _currentWeek.value,
                    month = _currentMonth.value
                )
            }
            weeklyBudgetDao.insertBudget(budget)
            loadCurrentWeekData()
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseDao.deleteExpense(expense)
            loadCurrentWeekData()
        }
    }
} 