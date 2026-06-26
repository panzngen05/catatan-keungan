package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryMetadata(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val isExpense: Boolean
) {
    companion object {
        val Categories = listOf(
            CategoryMetadata("Gaji", Icons.Default.Star, Color(0xFF4CAF50), isExpense = false),
            CategoryMetadata("Investasi", Icons.Default.AddCircle, Color(0xFF00BCD4), isExpense = false),
            CategoryMetadata("Makanan & Minuman", Icons.Default.ShoppingCart, Color(0xFFFF9800), isExpense = true),
            CategoryMetadata("Belanja", Icons.Default.ShoppingCart, Color(0xFFE91E63), isExpense = true),
            CategoryMetadata("Transportasi", Icons.Default.PlayArrow, Color(0xFF2196F3), isExpense = true),
            CategoryMetadata("Tagihan & Listrik", Icons.Default.Home, Color(0xFF9C27B0), isExpense = true),
            CategoryMetadata("Kesehatan", Icons.Default.Info, Color(0xFFF44336), isExpense = true),
            CategoryMetadata("Hiburan", Icons.Default.Build, Color(0xFF3F51B5), isExpense = true),
            CategoryMetadata("Lain-lain", Icons.Default.List, Color(0xFF607D8B), isExpense = true)
        )

        fun getCategoryColor(name: String): Color {
            return Categories.find { it.name.equals(name, ignoreCase = true) }?.color ?: Color(0xFF607D8B)
        }

        fun getCategoryIcon(name: String): ImageVector {
            return Categories.find { it.name.equals(name, ignoreCase = true) }?.icon ?: Icons.Default.List
        }
    }
}
