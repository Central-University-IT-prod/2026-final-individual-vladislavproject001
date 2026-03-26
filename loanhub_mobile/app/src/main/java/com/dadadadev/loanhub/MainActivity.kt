package com.dadadadev.loanhub

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.dadadadev.api.navigation.MyApplicationsRoute
import com.dadadadev.designsystem.theme.LoanHubTheme
import com.dadadadev.navigation.AppNavHost
import com.dadadadev.navigation.FeatureEntry
import org.koin.mp.KoinPlatform.getKoin

class MainActivity : ComponentActivity() {
    private val notificationsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()
        enableEdgeToEdge()
        setContent {
            LoanHubTheme {
                val navController = rememberNavController()

                val featureEntries = remember {
                    getKoin().getAll<FeatureEntry>()
                }

                Surface {
                    AppNavHost(
                        navController = navController,
                        startDestination = MyApplicationsRoute,
                        featureEntries = featureEntries,
                    )
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationsPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
