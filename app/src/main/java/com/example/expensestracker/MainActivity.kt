package com.example.expensestracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.expensestracker.data.ExpenseDatabase
import com.example.expensestracker.theme.ExpensesTrackerTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val db = ExpenseDatabase(applicationContext)
    enableEdgeToEdge()
    setContent {
      ExpensesTrackerTheme(darkTheme = true, dynamicColor = false) { 
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { 
          MainNavigation(db) 
        } 
      }
    }
  }
}
