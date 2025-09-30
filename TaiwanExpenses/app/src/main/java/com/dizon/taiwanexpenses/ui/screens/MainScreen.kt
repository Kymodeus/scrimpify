package com.dizon.taiwanexpenses.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dizon.taiwanexpenses.data.model.Expense
import com.dizon.taiwanexpenses.data.model.ExpenseCategory
import com.dizon.taiwanexpenses.ui.components.AddExpenseDialog
import com.dizon.taiwanexpenses.ui.components.ExpenseList
import com.dizon.taiwanexpenses.ui.viewmodel.ExpenseViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: ExpenseViewModel,
    onAddExpense: () -> Unit,
    onSettingsClick: () -> Unit,
    currentCurrency: String
) {
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var budgetAmount by remember { mutableStateOf("") }
    val budgetFocusRequester = remember { FocusRequester() }

    val currentMonth by viewModel.currentMonth.collectAsState()
    val currentWeek by viewModel.currentWeek.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val weeklyBudget by viewModel.weeklyBudget.collectAsState()
    val totalExpenses by viewModel.totalExpenses.collectAsState()

    val currentWeekStart = remember { LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) }
    val currentWeekEnd = remember { currentWeekStart.plusDays(6) }
    val selectedWeekStart = remember { mutableStateOf(currentWeekStart) }
    val selectedWeekEnd = remember { mutableStateOf(currentWeekEnd) }

    val weeklyExpenses = remember(selectedWeekStart.value, selectedWeekEnd.value) {
        expenses.filter { expense ->
            expense.date.isAfter(selectedWeekStart.value.minusDays(1)) &&
            expense.date.isBefore(selectedWeekEnd.value.plusDays(1))
        }
    }

    val budgetProgress = weeklyBudget?.let { budget ->
        if (budget.amount > 0) (totalExpenses.toDouble() / budget.amount).coerceIn(0.0, 1.0).toFloat() else 0f
    } ?: 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = { viewModel.setCurrentMonth(currentMonth.minusMonths(1)) }) {
                            Icon(Icons.Default.ArrowBack, "Previous month", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                        Text(
                            text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        IconButton(onClick = { viewModel.setCurrentMonth(currentMonth.plusMonths(1)) }) {
                            Icon(Icons.Default.ArrowForward, "Next month", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onAddExpense,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(Icons.Default.Add, "Add expense")
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, "Settings", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Week selection
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (week in 1..4) {
                    FilterChip(
                        selected = currentWeek == week,
                        onClick = { viewModel.setCurrentWeek(week) },
                        label = { Text("Week $week") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            // Budget section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Weekly Budget",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(
                            onClick = { 
                                budgetAmount = weeklyBudget?.amount?.toString() ?: ""
                                showBudgetDialog = true 
                            }
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit budget",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    
                    Text(
                        text = "$currentCurrency ${weeklyBudget?.amount ?: 0.0}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    LinearProgressIndicator(
                        progress = { budgetProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = when {
                            totalExpenses > (weeklyBudget?.amount ?: 0.0) -> MaterialTheme.colorScheme.error
                            totalExpenses > (weeklyBudget?.amount ?: 0.0) * 0.8 -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.primary
                        },
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    
                    Text(
                        text = "Spent: $currentCurrency $totalExpenses",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Expenses list
            ExpenseList(
                expenses = weeklyExpenses,
                onDeleteExpense = { viewModel.deleteExpense(it) },
                currentCurrency = currentCurrency,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showAddExpenseDialog) {
        AddExpenseDialog(
            onDismiss = { showAddExpenseDialog = false },
            onConfirm = { amount: Double, description: String, category: ExpenseCategory ->
                viewModel.addExpense(amount, description, category)
                showAddExpenseDialog = false
            }
        )
    }

    if (showBudgetDialog) {
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = { Text("Set Weekly Budget") },
            text = {
                OutlinedTextField(
                    value = budgetAmount,
                    onValueChange = { budgetAmount = it },
                    label = { Text("Budget Amount") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(budgetFocusRequester),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onDone = {
                            budgetAmount.toDoubleOrNull()?.let { amount ->
                                viewModel.setWeeklyBudget(amount)
                            }
                            showBudgetDialog = false
                        }
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        budgetAmount.toDoubleOrNull()?.let { amount ->
                            viewModel.setWeeklyBudget(amount)
                        }
                        showBudgetDialog = false
                    }
                ) {
                    Text("Set", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )

        // Request focus on budget amount field when dialog opens
        LaunchedEffect(Unit) {
            budgetFocusRequester.requestFocus()
        }
    }
} 