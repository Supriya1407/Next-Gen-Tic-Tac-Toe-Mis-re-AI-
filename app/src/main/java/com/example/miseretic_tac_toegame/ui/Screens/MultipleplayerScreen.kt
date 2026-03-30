@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.miseretic_tac_toegame.ui.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.miseretic_tac_toegame.Routes

@Composable
fun MultipleplayerScreen(navController: NavHostController) {
    Column(
        Modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Choose Multiplayer Mode", style = MaterialTheme.typography.titleLarge)

        ElevatedCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🎮 Same Device (Pass & Play)", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Play locally on a single phone by taking turns.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = { navController.navigate(Routes.LOCAL_MULTIPLAYER) },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Start Local Game")
                }
            }
        }

        ElevatedCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🔗 Two Devices (Bluetooth)", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Host on one phone and join from another to play over Bluetooth.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = { navController.navigate(Routes.BT_MULTIPLAYER) },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Open Bluetooth Lobby")
                }
            }
        }
    }
}
