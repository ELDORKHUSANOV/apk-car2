package uz.eldor.carmonitor.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Bosh sahifa", Icons.Default.Home),
    DIAGNOSTICS("diagnostics", "Diagnostika", Icons.Default.Build),
    MONITORING("monitoring", "Monitoring", Icons.Default.PlayArrow),
    EXPENSES("expenses", "Xarajatlar", Icons.Default.ShoppingCart),
    PROFILE("profile", "Profil", Icons.Default.Person),
}

@Composable
fun AppRoot() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = current == tab.route,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Tab.HOME.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(Tab.HOME.route) { HomeScreen() }
            composable(Tab.DIAGNOSTICS.route) {
                PlaceholderScreen("Diagnostika", "DTC va Freeze Frame (5-bosqich).")
            }
            composable(Tab.MONITORING.route) {
                PlaceholderScreen("Monitoring", "Jonli parametrlar (6-bosqich).")
            }
            composable(Tab.EXPENSES.route) {
                PlaceholderScreen("Xarajatlar", "Yoqilg'i, texnik xizmat, xarajatlar (7-bosqich).")
            }
            composable(Tab.PROFILE.route) {
                PlaceholderScreen("Profil", "Avtomobil profillari va sozlamalar (2-bosqich).")
            }
        }
    }
}
