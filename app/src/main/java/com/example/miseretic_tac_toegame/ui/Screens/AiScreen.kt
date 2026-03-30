package com.example.miseretic_tac_toegame.ui.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.miseretic_tac_toegame.Routes

@Composable
fun AiScreen(navController: NavHostController) {
    var difficulty by remember { mutableStateOf("Medium") }
    val options = listOf("Easy", "Medium", "Hard")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Settings - Choose difficulty", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        options.forEach { opt ->
            Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()

            ) {
                RadioButton(selected = (difficulty == opt), onClick = { difficulty = opt })
                Spacer(modifier = Modifier.width(10.dp))
                Text(opt, style = MaterialTheme.typography.bodyLarge)
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Start button - navigates to game screen
        Button(
            onClick = {

                navController.navigate("game/ai/${difficulty}")
            },
            modifier = Modifier.widthIn(min = 220.dp)
        ) {
            Text("Start Game ($difficulty)")
        }

        Spacer(modifier = Modifier.height(12.dp))


    }
}
