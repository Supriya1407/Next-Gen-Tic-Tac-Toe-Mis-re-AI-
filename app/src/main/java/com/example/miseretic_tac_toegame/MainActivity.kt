@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.miseretic_tac_toegame

import com.example.miseretic_tac_toegame.ui.Screens.MultipleplayerScreen
import com.example.miseretic_tac_toegame.ui.Screens.LocalMultiplayerGameScreen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.miseretic_tac_toegame.ui.HomeScreen
import com.example.miseretic_tac_toegame.ui.Screens.AiGameScreen
import com.example.miseretic_tac_toegame.ui.Screens.AiScreen
import com.example.miseretic_tac_toegame.ui.Screens.HistoryScreen
import com.example.miseretic_tac_toegame.ui.Screens.HowToPlayScreen
import com.example.miseretic_tac_toegame.ui.theme.MisereTicTacToeGameTheme
import androidx.activity.result.contract.ActivityResultContracts
import com.example.miseretic_tac_toegame.ble.BtPermissions

object Routes {
    const val HOME = "home"
    const val AI = "ai"
    const val MULTIPLAYER = "multiplayer"
    const val LOCAL_MULTIPLAYER = "local_multiplayer"
    const val HISTORY = "history"
    const val HOW_TO_PLAY = "how_to_play"
    const val BT_MULTIPLAYER = "bt_multiplayer"

    const val BT_GAME = "bt_game"
}

class MainActivity : ComponentActivity() {

    private val btPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* ignore */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        btPermLauncher.launch(BtPermissions.needed)

        enableEdgeToEdge()
        setContent {
            MisereTicTacToeGameTheme {
                val navController = rememberNavController()
                AppScaffold(navController)
            }
        }
    }
}


@Composable
fun AppScaffold(navController: NavHostController) {
    // Root scaffold — top bar is provided by ScreenWithTopBar per-screen
    Scaffold { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                // Hide the top bar on the home screen so the background is full-bleed
                ScreenWithTopBar(
                    title = "Misere Tic-tac-toe",
                    navController = navController,
                    showTopBar = false,
                    showHomeIcon = false
                ) {
                    HomeScreen(navController)
                }
            }
            composable(Routes.BT_MULTIPLAYER) {
                ScreenWithTopBar(title = "Bluetooth Multiplayer", navController) {
                    com.example.miseretic_tac_toegame.ui.Screens.BluetoothMultiplayerScreen(navController)
                }
            }
            composable(Routes.BT_GAME) {
                com.example.miseretic_tac_toegame.ui.Screens.BluetoothGameScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(Routes.AI) {
                ScreenWithTopBar("Misere Tic-tac-toe - AI Mode", navController) {
                    AiScreen(navController)
                }
            }

            composable("game/ai/{difficulty}") { backStackEntry ->
                val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "Medium"
                ScreenWithTopBar("Misere Tic-tac-toe - AI Mode", navController) {
                    AiGameScreen(navController = navController, difficulty = difficulty)
                }
            }

            composable(Routes.MULTIPLAYER) {
                ScreenWithTopBar(title = "Play with a Human", navController) {
                    MultipleplayerScreen(navController)
                }
            }
            composable(Routes.LOCAL_MULTIPLAYER) {
                LocalMultiplayerGameScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }


            composable(Routes.HISTORY) {
                ScreenWithTopBar("Misere Tic-tac-toe", navController) {
                    HistoryScreen(navController)
                }
            }

            composable(Routes.HOW_TO_PLAY) {
                ScreenWithTopBar("Misere Tic-tac-toe", navController) {
                    HowToPlayScreen(navController)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenWithTopBar(
    title: String,
    navController: NavHostController,
    showTopBar: Boolean = true,
    showHomeIcon: Boolean = true,
    content: @Composable () -> Unit
) {
    Scaffold(
        topBar = {
            if (showTopBar) {
                TopAppBar(
                    title = { Text(title, style = TextStyle(
                        fontSize = 18.sp,
                    ),) },
                    navigationIcon = {
                        if (showHomeIcon) {
                            IconButton(onClick = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.HOME) { inclusive = true }
                                }
                            }) {
                                Icon(Icons.Default.Home, contentDescription = "Home")
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
fun PlaceholderScreen(text: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}
