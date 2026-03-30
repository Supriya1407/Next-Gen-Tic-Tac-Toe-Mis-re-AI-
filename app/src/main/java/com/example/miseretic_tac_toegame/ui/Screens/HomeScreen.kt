package com.example.miseretic_tac_toegame.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.miseretic_tac_toegame.R
import com.example.miseretic_tac_toegame.Routes
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.bg_miseretictactoe),
            contentDescription = "TicTacToe background",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(5.dp)
        )

        Box(modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()                 // safe area for content only
                .padding(horizontal = 32.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // entrance animation for title and tagline
            val visible = remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(120)
                visible.value = true
            }

            AnimatedVisibility(
                visible = visible.value,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -80 })
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Misère Tic-Tac-Toe",
                        style = TextStyle(
                            fontSize = 35.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        ),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Win by Breaking the Rules of Winning",
                        style = TextStyle(
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.95f)
                        ),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }

            Spacer(modifier = Modifier.height(56.dp))

            // Buttons with slight staggered animation
            AnimatedGameButton(
                delayMillis = 320,
                label = "Challenge AI",
                icon = Icons.Default.PlayArrow,
                onClick = { navController.navigate(Routes.AI) },
                color = Color(0xFF4B6CB7)
            )

            AnimatedGameButton(
                delayMillis = 470,
                label = "Play with a Friend",
                icon = Icons.Default.Person,
                onClick = { navController.navigate(Routes.MULTIPLAYER) },
                color = Color(0xFF5A8F7B)
            )

            AnimatedGameButton(
                delayMillis = 620,
                label = "Game History",
                icon = Icons.Default.History,
                onClick = { navController.navigate(Routes.HISTORY) },
                color = Color(0xFF7C6A9F)
            )

            AnimatedGameButton(
                delayMillis = 770,
                label = "How to Play",
                icon = Icons.Default.HelpOutline,
                onClick = { navController.navigate(Routes.HOW_TO_PLAY) },
                color = Color(0xFF6C8FD6)
            )
        }
    }
}


@Composable
private fun AnimatedGameButton(
    delayMillis: Int,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    color: Color
) {
    val visible = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        visible.value = true
    }

    AnimatedVisibility(
        visible = visible.value,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
    ) {
        ElevatedButton(
            onClick = onClick,
            colors = ButtonDefaults.elevatedButtonColors(containerColor = color),
            shape = RoundedCornerShape(40.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(vertical = 6.dp)
                .shadow(6.dp, RoundedCornerShape(40.dp))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
