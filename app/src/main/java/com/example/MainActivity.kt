package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.data.database.Ride29Database
import com.example.data.repository.Ride29Repository
import com.example.ui.screens.Ride29AppContent
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.Ride29ViewModel
import com.example.ui.viewmodel.Ride29ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val database = Ride29Database.getDatabase(applicationContext, lifecycleScope)
        val repository = Ride29Repository(database.ride29Dao())
        
        setContent {
            MyApplicationTheme {
                val viewModel: Ride29ViewModel by viewModels {
                    Ride29ViewModelFactory(repository)
                }
                Ride29AppContent(viewModel = viewModel)
            }
        }
    }
}
