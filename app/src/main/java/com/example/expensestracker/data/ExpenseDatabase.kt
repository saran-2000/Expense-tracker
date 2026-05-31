package com.example.expensestracker.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

data class Transaction(
    val id: Int,
    val amount: Double,
    val type: String, // "EXPENSE" or "INCOME"
    val category: String,
    val date: Long,
    val note: String
)

data class Budget(
    val category: String,
    val amountLimit: Double
)

class ExpenseDatabase(context: Context) {

    private val dbHelper = DBHelper(context)
    private val changeNotifier = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }

    fun observeTransactions(): Flow<List<Transaction>> = changeNotifier
        .onStart { emit(Unit) }
        .map { getAllTransactions() }

    fun observeBudgets(): Flow<List<Budget>> = changeNotifier
        .onStart { emit(Unit) }
        .map { getAllBudgets() }

    fun insertTransaction(amount: Double, type: String, category: String, date: Long, note: String) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_AMOUNT, amount)
            put(COLUMN_TYPE, type)
            put(COLUMN_CATEGORY, category)
            put(COLUMN_DATE, date)
            put(COLUMN_NOTE, note)
        }
        db.insert(TABLE_TRANSACTIONS, null, values)
        changeNotifier.tryEmit(Unit)
    }

    fun updateTransaction(id: Int, amount: Double, type: String, category: String, date: Long, note: String) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_AMOUNT, amount)
            put(COLUMN_TYPE, type)
            put(COLUMN_CATEGORY, category)
            put(COLUMN_DATE, date)
            put(COLUMN_NOTE, note)
        }
        db.update(TABLE_TRANSACTIONS, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
        changeNotifier.tryEmit(Unit)
    }

    fun deleteTransaction(id: Int) {
        val db = dbHelper.writableDatabase
        db.delete(TABLE_TRANSACTIONS, "$COLUMN_ID = ?", arrayOf(id.toString()))
        changeNotifier.tryEmit(Unit)
    }

    fun insertOrUpdateBudget(category: String, amountLimit: Double) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_BUDGET_CATEGORY, category)
            put(COLUMN_BUDGET_LIMIT, amountLimit)
        }
        db.insertWithOnConflict(TABLE_BUDGETS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        changeNotifier.tryEmit(Unit)
    }

    private fun getAllTransactions(): List<Transaction> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            TABLE_TRANSACTIONS,
            null, null, null, null, null,
            "$COLUMN_DATE DESC"
        )
        val list = mutableListOf<Transaction>()
        with(cursor) {
            while (moveToNext()) {
                list.add(
                    Transaction(
                        id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
                        amount = getDouble(getColumnIndexOrThrow(COLUMN_AMOUNT)),
                        type = getString(getColumnIndexOrThrow(COLUMN_TYPE)),
                        category = getString(getColumnIndexOrThrow(COLUMN_CATEGORY)),
                        date = getLong(getColumnIndexOrThrow(COLUMN_DATE)),
                        note = getString(getColumnIndexOrThrow(COLUMN_NOTE))
                    )
                )
            }
            close()
        }
        return list
    }

    private fun getAllBudgets(): List<Budget> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            TABLE_BUDGETS,
            null, null, null, null, null, null
        )
        val list = mutableListOf<Budget>()
        with(cursor) {
            while (moveToNext()) {
                list.add(
                    Budget(
                        category = getString(getColumnIndexOrThrow(COLUMN_BUDGET_CATEGORY)),
                        amountLimit = getDouble(getColumnIndexOrThrow(COLUMN_BUDGET_LIMIT))
                    )
                )
            }
            close()
        }
        return list
    }

    private class DBHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(CREATE_TABLE_TRANSACTIONS)
            db.execSQL(CREATE_TABLE_BUDGETS)
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_BUDGETS")
            onCreate(db)
        }
    }

    companion object {
        private const val DATABASE_NAME = "expenses_tracker.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_TRANSACTIONS = "transactions"
        private const val COLUMN_ID = "id"
        private const val COLUMN_AMOUNT = "amount"
        private const val COLUMN_TYPE = "type"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_DATE = "date"
        private const val COLUMN_NOTE = "note"

        private const val TABLE_BUDGETS = "budgets"
        private const val COLUMN_BUDGET_CATEGORY = "category"
        private const val COLUMN_BUDGET_LIMIT = "limit_amount"

        private const val CREATE_TABLE_TRANSACTIONS = """
            CREATE TABLE $TABLE_TRANSACTIONS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_AMOUNT REAL NOT NULL,
                $COLUMN_TYPE TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_DATE INTEGER NOT NULL,
                $COLUMN_NOTE TEXT NOT NULL
            )
        """

        private const val CREATE_TABLE_BUDGETS = """
            CREATE TABLE $TABLE_BUDGETS (
                $COLUMN_BUDGET_CATEGORY TEXT PRIMARY KEY,
                $COLUMN_BUDGET_LIMIT REAL NOT NULL
            )
        """
    }
}
