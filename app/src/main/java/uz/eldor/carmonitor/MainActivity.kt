package uz.eldor.carmonitor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint
import uz.eldor.carmonitor.ui.AppRoot
import uz.eldor.carmonitor.ui.theme.CarMonitorTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CarMonitorTheme {
                AppRoot()
            }
        }
    }
}
