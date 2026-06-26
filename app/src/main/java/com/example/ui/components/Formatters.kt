package com.example.ui.components

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    fun formatRupiah(amount: Double): String {
        val localeID = Locale("in", "ID")
        val decimalFormat = DecimalFormat.getCurrencyInstance(localeID) as DecimalFormat
        
        // Remove trailing decimal fractions if they are zero
        val symbols = decimalFormat.decimalFormatSymbols
        symbols.currencySymbol = "Rp "
        decimalFormat.decimalFormatSymbols = symbols
        decimalFormat.maximumFractionDigits = 0
        
        return decimalFormat.format(amount)
    }

    fun formatDate(timestamp: Long): String {
        val localeID = Locale("in", "ID")
        val sdf = SimpleDateFormat("dd MMM yyyy", localeID)
        return sdf.format(Date(timestamp))
    }

    fun formatDateShort(timestamp: Long): String {
        val localeID = Locale("in", "ID")
        val sdf = SimpleDateFormat("dd/MM/yy", localeID)
        return sdf.format(Date(timestamp))
    }
}
