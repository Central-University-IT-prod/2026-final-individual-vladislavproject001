package com.dadadadev.loanhub_manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.dadadadev.loanhub_manager.feature.catalog.presentation.CatalogRoute
import com.dadadadev.common.designsystem.theme.LoanHubManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoanHubManagerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CatalogRoute()
                }
            }
        }
    }
}
