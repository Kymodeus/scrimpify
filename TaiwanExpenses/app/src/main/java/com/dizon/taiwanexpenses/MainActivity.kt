package com.dizon.taiwanexpenses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.dizon.taiwanexpenses.ui.components.AddExpenseDialog
import com.dizon.taiwanexpenses.ui.screens.MainScreen
import com.dizon.taiwanexpenses.ui.screens.SettingsScreen
import com.dizon.taiwanexpenses.ui.theme.TaiwanExpensesTheme
import com.dizon.taiwanexpenses.ui.viewmodel.ExpenseViewModel
import com.dizon.taiwanexpenses.ui.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    private val expenseViewModel: ExpenseViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var showAddExpenseDialog by remember { mutableStateOf(false) }
            var showSettings by remember { mutableStateOf(false) }
            
            val isDarkMode by settingsViewModel.isDarkMode.collectAsState()
            val currentCurrency by settingsViewModel.currentCurrency.collectAsState()

            TaiwanExpensesTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (showSettings) {
                        SettingsScreen(
                            viewModel = settingsViewModel,
                            onNavigateBack = { showSettings = false }
                        )
                    } else {
                        MainScreen(
                            viewModel = expenseViewModel,
                            onAddExpense = { showAddExpenseDialog = true },
                            onSettingsClick = { showSettings = true },
                            currentCurrency = currentCurrency
                        )
                    }

                    if (showAddExpenseDialog) {
                        AddExpenseDialog(
                            onDismiss = { showAddExpenseDialog = false },
                            onConfirm = { amount, description, category ->
                                expenseViewModel.addExpense(amount, description, category)
                                showAddExpenseDialog = false
                            }
                        )
                    }
                }
            }
        }
    }
}