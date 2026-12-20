package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.os.OsViewModel
import com.example.os.ui.screens.OsRootContainer
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val osViewModel: OsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by osViewModel.uiState.collectAsStateWithLifecycle()
            MyApplicationTheme(darkTheme = state.isDarkMode) {
                OsRootContainer(viewModel = osViewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        osViewModel.refreshSystemState()
    }
}
