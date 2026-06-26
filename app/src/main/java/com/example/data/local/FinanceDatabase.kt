package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.Budget
import com.example.data.model.Transaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(entities = [Transaction::class, Budget::class], version = 1, exportSchema = false)
abstract class FinanceDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        @Volatile
        private var INSTANCE: FinanceDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): FinanceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FinanceDatabase::class.java,
                    "finance_database"
                )
                    .addCallback(FinanceDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class FinanceDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.transactionDao(), database.budgetDao())
                }
            }
        }

        suspend fun populateDatabase(transactionDao: TransactionDao, budgetDao: BudgetDao) {
            val calendar = Calendar.getInstance()
            val month = calendar.get(Calendar.MONTH) + 1
            val year = calendar.get(Calendar.YEAR)
            val monthYearStr = String.format("%02d-%d", month, year)

            // Setup default budgets
            budgetDao.insertBudget(Budget(category = "Makanan & Minuman", amount = 1500000.0, monthYear = monthYearStr))
            budgetDao.insertBudget(Budget(category = "Transportasi", amount = 600000.0, monthYear = monthYearStr))
            budgetDao.insertBudget(Budget(category = "Belanja", amount = 1000000.0, monthYear = monthYearStr))
            budgetDao.insertBudget(Budget(category = "Hiburan", amount = 500000.0, monthYear = monthYearStr))

            // Add sample transactions
            // Income
            transactionDao.insertTransaction(
                Transaction(
                    title = "Gaji Bulanan",
                    amount = 6500000.0,
                    type = Transaction.TYPE_INCOME,
                    category = "Gaji",
                    date = getPastDateTimestamp(0, 9, 0), // Today 9 AM
                    note = "Gaji pokok kantor utama"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "Hasil Investasi Reksa Dana",
                    amount = 350000.0,
                    type = Transaction.TYPE_INCOME,
                    category = "Investasi",
                    date = getPastDateTimestamp(2, 14, 30), // 2 days ago
                    note = "Dividen reksa dana pasar uang"
                )
            )

            // Expenses
            transactionDao.insertTransaction(
                Transaction(
                    title = "Belanja Bulanan Supermarket",
                    amount = 450000.0,
                    type = Transaction.TYPE_EXPENSE,
                    category = "Belanja",
                    date = getPastDateTimestamp(1, 10, 15), // Yesterday 10:15 AM
                    note = "Bahan dapur, sabun, minyak"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "Makan Siang Nasi Padang",
                    amount = 35000.0,
                    type = Transaction.TYPE_EXPENSE,
                    category = "Makanan & Minuman",
                    date = getPastDateTimestamp(0, 12, 30), // Today 12:30 PM
                    note = "Makan bersama tim"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "Isi Bensin Motor",
                    amount = 50000.0,
                    type = Transaction.TYPE_EXPENSE,
                    category = "Transportasi",
                    date = getPastDateTimestamp(3, 16, 0), // 3 days ago
                    note = "Pertalite full tank"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "Nonton Bioskop Weekend",
                    amount = 75000.0,
                    type = Transaction.TYPE_EXPENSE,
                    category = "Hiburan",
                    date = getPastDateTimestamp(4, 19, 45), // 4 days ago
                    note = "Tiket + popcorn"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "Beli Obat Flu",
                    amount = 25000.0,
                    type = Transaction.TYPE_EXPENSE,
                    category = "Kesehatan",
                    date = getPastDateTimestamp(2, 20, 0), // 2 days ago
                    note = "Apotek Sehat"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    title = "Bayar Tagihan Wi-Fi",
                    amount = 325000.0,
                    type = Transaction.TYPE_EXPENSE,
                    category = "Tagihan & Listrik",
                    date = getPastDateTimestamp(5, 8, 30), // 5 days ago
                    note = "Indihome internet"
                )
            )
        }

        private fun getPastDateTimestamp(daysAgo: Int, hour: Int, minute: Int): Long {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -daysAgo)
            calendar.set(Calendar.HOUR_OF_DAY, hour)
            calendar.set(Calendar.MINUTE, minute)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            return calendar.timeInMillis
        }
    }
}
