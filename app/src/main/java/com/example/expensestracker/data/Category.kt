package com.example.expensestracker.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class Category(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val isExpense: Boolean
) {
    companion object {
        val Food = Category("food", "Food & Dining", Icons.Default.Restaurant, Color(0xFFFF5252), true)
        val Shopping = Category("shopping", "Shopping", Icons.Default.ShoppingCart, Color(0xFFE040FB), true)
        val Transport = Category("transport", "Transportation", Icons.Default.DirectionsCar, Color(0xFF448AFF), true)
        val Entertainment = Category("entertainment", "Entertainment", Icons.Default.Movie, Color(0xFFFF4081), true)
        val Gasoline = Category("gasoline", "Gasoline & Fuel", Icons.Default.LocalGasStation, Color(0xFFFFA726), true)
        val Utilities = Category("utilities", "Bills & Utilities", Icons.Default.Receipt, Color(0xFFFFC107), true)
        val Health = Category("health", "Health & Fitness", Icons.Default.MedicalServices, Color(0xFF00E676), true)
        val Travel = Category("travel", "Travel", Icons.Default.Flight, Color(0xFF00E5FF), true)
        val OtherExpense = Category("other_expense", "Other", Icons.Default.Category, Color(0xFF90A4AE), true)

        val Salary = Category("salary", "Salary", Icons.Default.Work, Color(0xFF4CAF50), false)
        val Investments = Category("investments", "Investments", Icons.Default.TrendingUp, Color(0xFF2196F3), false)
        val Gifts = Category("gifts", "Gifts", Icons.Default.Redeem, Color(0xFFFF9800), false)
        val SideHustle = Category("side_hustle", "Side Hustle", Icons.Default.MonetizationOn, Color(0xFF7C4DFF), false)
        val OtherIncome = Category("other_income", "Other", Icons.Default.Category, Color(0xFFB0BEC5), false)

        val expenseCategories = listOf(Food, Gasoline, Entertainment, Shopping, Transport, Utilities, Health, Travel, OtherExpense)
        val incomeCategories = listOf(Salary, Investments, Gifts, SideHustle, OtherIncome)
        val allCategories = expenseCategories + incomeCategories

        fun getById(id: String): Category {
            return allCategories.find { it.id == id } ?: OtherExpense
        }
    }
}
