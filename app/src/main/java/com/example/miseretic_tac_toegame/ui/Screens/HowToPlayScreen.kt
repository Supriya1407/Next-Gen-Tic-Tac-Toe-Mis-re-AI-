package com.example.miseretic_tac_toegame.ui.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController


@Composable
fun HowToPlayScreen(navController: NavHostController) {
    val scrollState = rememberScrollState()
//instructions on how user can play the game
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(
            text = "How to play ?",
            style = TextStyle(
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
            ),
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "A small twist on classic Tic-Tac-Toe. Make a line of three and you lose!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
            modifier = Modifier.padding(bottom = 18.dp)
        )

        BulletRow(
            icon = Icons.Filled.CheckCircle,
            title = "Turn order",
            description = "Players alternate placing X and O on a 3×3 board. X typically goes first."
        )

        Spacer(modifier = Modifier.height(12.dp))

        BulletRow(
            icon = Icons.Filled.Info,
            title = "Loss condition",
            description = "If you create a straight line of three of your own marks (row, column, diagonal), you immediately LOSE."
        )

        Spacer(modifier = Modifier.height(12.dp))

        BulletRow(
            icon = Icons.Filled.Star,
            title = "Goal",
            description = "Don't make three-in-a-row. Instead, force your opponent into making it."
        )

        Spacer(modifier = Modifier.height(12.dp))

        BulletRow(
            icon = Icons.Filled.Lightbulb,
            title = "Tip",
            description = "The center is powerful but risky — control it carefully to avoid forced losing moves."
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun BulletRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            tonalElevation = 2.dp,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = "$title icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = description, style = MaterialTheme.typography.bodyMedium, lineHeight = 20.sp)
        }
    }
}
