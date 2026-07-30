package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.ui.screens.MainScreen
import com.example.ui.theme.DialyseTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDark by mainViewModel.isDarkTheme.collectAsState()
            val fontScale by mainViewModel.fontScaleMultiplier.collectAsState()

            DialyseTheme(
                darkTheme = isDark,
                fontScaleMultiplier = fontScale
            ) {
                MainScreen(viewModel = mainViewModel)
            }
        }
    }
}

