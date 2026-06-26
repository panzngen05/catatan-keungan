package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val type: String, // "PEMASUKAN" or "PENGELUARAN"
    val category: String,
    val date: Long, // timestamp
    val note: String = ""
) {
    companion object {
        const val TYPE_INCOME = "PEMASUKAN"
        const val TYPE_EXPENSE = "PENGELUARAN"
    }
}
