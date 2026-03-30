@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.miseretic_tac_toegame.ui.Screens

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.miseretic_tac_toegame.Routes
import com.example.miseretic_tac_toegame.ble.BluetoothController
import com.example.miseretic_tac_toegame.ble.BtState

@Composable
fun BluetoothMultiplayerScreen(navController: NavHostController) {
    val ctx = LocalContext.current
    val state by BluetoothController.state.collectAsState()

    LaunchedEffect(state) {
        if (state is BtState.Connected) {
            navController.navigate(Routes.BT_GAME)
        }
    }

    Column(Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Bluetooth Lobby", style = MaterialTheme.typography.titleLarge)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                (ctx as? Activity)?.startActivity(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                (ctx as? Activity)?.startActivity(
                    Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE)
                        .putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300)
                )
                BluetoothController.startServer()   // Host
            }) { Text("Host (Wait)") }

            Button(onClick = { BluetoothController.startScan(ctx) }) { Text("Scan & Join") }

            Button(onClick = {
                if (state is BtState.Scanning) BluetoothController.stopScan(ctx)
                BluetoothController.stopAll()
            }) { Text("Stop") }
        }

        Text(
            "Status: " + when (state) {
                is BtState.Idle -> "Idle"
                is BtState.Advertising -> "Hosting (waiting for connection)"
                is BtState.Scanning -> "Scanning…"
                is BtState.Connecting -> "Connecting…"
                is BtState.Connected -> "Connected!"
                is BtState.Error -> "Error: ${(state as BtState.Error).msg}"
            }
        )

        if (state is BtState.Scanning) {
            val devices = (state as BtState.Scanning).devices
            Spacer(Modifier.height(8.dp))
            Text("Tap a device to connect:")
            LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                items(devices) { d ->
                    val name = d.name ?: "(Unknown)"
                    val addr = d.address ?: ""
                    Text(
                        "$name  •  $addr",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { BluetoothController.connectTo(d) }
                            .padding(vertical = 12.dp, horizontal = 8.dp)
                    )
                    Divider()
                }
            }
        }
    }
}
