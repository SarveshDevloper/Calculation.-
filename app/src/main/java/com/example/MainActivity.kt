package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.SpeedDuriScreen
import com.example.ui.theme.SpeedDuriTheme
import com.example.viewmodel.SpeedDuriViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpeedDuriTheme {
                val speedDuriViewModel: SpeedDuriViewModel = viewModel()
                SpeedDuriScreen(viewModel = speedDuriViewModel)
            }
        }
    }
}
