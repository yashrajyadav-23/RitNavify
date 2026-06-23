package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.db.AppDatabase
import com.example.db.SavedSpotRepository
import com.example.ui.CampusApp
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.CampusViewModel
import com.example.viewmodel.CampusViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup database & repositories
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = SavedSpotRepository(database.savedSpotDao())
        
        // Initialize state view models using dynamic repository injected factory
        val viewModel: CampusViewModel by viewModels {
            CampusViewModelFactory(repository, applicationContext)
        }

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) { // Use our beautiful Light Bento Mode!
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.ui.graphics.Color(0xFFFEF7FF) // bg-[#FEF7FF]
                ) {
                    CampusApp(viewModel = viewModel)
                }
            }
        }
    }
}
