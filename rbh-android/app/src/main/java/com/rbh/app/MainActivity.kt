package com.rbh.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rbh.app.navigation.AppNavigation
import com.rbh.app.ui.theme.RaithaBharosaTheme
import com.rbh.app.viewmodel.AppViewModel
import com.rbh.app.viewmodel.AppViewModelFactory

import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            RaithaBharosaTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val factory = AppViewModelFactory(applicationContext)
                    val viewModel: AppViewModel = viewModel(factory = factory)
                    AppNavigation(viewModel = viewModel)
                }
            }
        }
    }
}
