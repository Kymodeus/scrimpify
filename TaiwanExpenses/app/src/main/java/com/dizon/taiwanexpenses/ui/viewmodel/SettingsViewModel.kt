package com.dizon.taiwanexpenses.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class Currency(
    val symbol: String,
    val name: String,
    val code: String
)

class SettingsViewModel : ViewModel() {
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _currentCurrency = MutableStateFlow("NT$")
    val currentCurrency: StateFlow<String> = _currentCurrency.asStateFlow()

    private val _showCurrencyDialog = MutableStateFlow(false)
    val showCurrencyDialog: StateFlow<Boolean> = _showCurrencyDialog.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val availableCurrencies = listOf(
        // Priority currencies at the top
        Currency("₱", "Philippine Peso", "PHP"),
        Currency("NT$", "New Taiwan Dollar", "TWD"),
        
        // Rest in alphabetical order
        Currency("د.إ", "UAE Dirham", "AED"),
        Currency("$", "Argentine Peso", "ARS"),
        Currency("$", "Australian Dollar", "AUD"),
        Currency("R$", "Brazilian Real", "BRL"),
        Currency("$", "Canadian Dollar", "CAD"),
        Currency("¥", "Chinese Yuan", "CNY"),
        Currency("Kč", "Czech Koruna", "CZK"),
        Currency("kr", "Danish Krone", "DKK"),
        Currency("€", "Euro", "EUR"),
        Currency("£", "British Pound", "GBP"),
        Currency("$", "Hong Kong Dollar", "HKD"),
        Currency("₹", "Indian Rupee", "INR"),
        Currency("Rp", "Indonesian Rupiah", "IDR"),
        Currency("¥", "Japanese Yen", "JPY"),
        Currency("₩", "South Korean Won", "KRW"),
        Currency("RM", "Malaysian Ringgit", "MYR"),
        Currency("$", "Mexican Peso", "MXN"),
        Currency("$", "New Zealand Dollar", "NZD"),
        Currency("kr", "Norwegian Krone", "NOK"),
        Currency("₱", "Philippine Peso", "PHP"),
        Currency("zł", "Polish Złoty", "PLN"),
        Currency("₽", "Russian Ruble", "RUB"),
        Currency("$", "Singapore Dollar", "SGD"),
        Currency("R", "South African Rand", "ZAR"),
        Currency("kr", "Swedish Krona", "SEK"),
        Currency("₣", "Swiss Franc", "CHF"),
        Currency("NT$", "New Taiwan Dollar", "TWD"),
        Currency("฿", "Thai Baht", "THB"),
        Currency("₺", "Turkish Lira", "TRY"),
        Currency("$", "US Dollar", "USD"),
        Currency("₫", "Vietnamese Dong", "VND")
    )

    val filteredCurrencies = searchQuery.map { query ->
        if (query.isBlank()) {
            availableCurrencies
        } else {
            availableCurrencies.filter { currency ->
                currency.name.contains(query, ignoreCase = true) ||
                currency.code.contains(query, ignoreCase = true) ||
                currency.symbol.contains(query, ignoreCase = true)
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            _isDarkMode.value = enabled
        }
    }

    fun setCurrency(currency: String) {
        viewModelScope.launch {
            _currentCurrency.value = currency
            _showCurrencyDialog.value = false
            _searchQuery.value = "" // Reset search when currency is selected
        }
    }

    fun showCurrencyDialog() {
        viewModelScope.launch {
            _showCurrencyDialog.value = true
            _searchQuery.value = "" // Reset search when dialog is opened
        }
    }

    fun hideCurrencyDialog() {
        viewModelScope.launch {
            _showCurrencyDialog.value = false
            _searchQuery.value = "" // Reset search when dialog is closed
        }
    }

    fun updateSearchQuery(query: String) {
        viewModelScope.launch {
            _searchQuery.value = query
        }
    }
} 