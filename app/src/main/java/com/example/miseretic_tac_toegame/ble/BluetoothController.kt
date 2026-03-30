package com.example.miseretic_tac_toegame.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException

sealed class BtState {
    data object Idle : BtState()
    data object Advertising : BtState()
    data class Scanning(val devices: List<BluetoothDevice>) : BtState()
    data class Connecting(val device: BluetoothDevice) : BtState()
    data class Connected(val device: BluetoothDevice) : BtState()
    data class Error(val msg: String) : BtState()
}

object BluetoothController {
    private const val TAG = "BtTicTacToe"

    private var adapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var serverSocket: BluetoothServerSocket? = null
    private var socket: BluetoothSocket? = null

    private val _state = MutableStateFlow<BtState>(BtState.Idle)
    val state: StateFlow<BtState> = _state.asStateFlow()

    private val _inboundJson = MutableSharedFlow<JSONObject>(extraBufferCapacity = 64)
    val inboundJson: SharedFlow<JSONObject> = _inboundJson.asSharedFlow()

    private var scanReceiverRegistered = false
    private var discovered = linkedSetOf<BluetoothDevice>()
    private var appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Tracks whether this device is the host (server) or client (joiner). */
    var isServer: Boolean = false
        private set

    fun isSupported(): Boolean = adapter != null

    // ---------- Server (host) ----------
    @SuppressLint("MissingPermission")
    fun startServer() {
        stopAll()
        isServer = true
        _state.value = BtState.Advertising
        appScope.launch {
            try {
                serverSocket = adapter?.listenUsingInsecureRfcommWithServiceRecord(
                    "MisereTicTacToe", BtConstants.APP_UUID
                )
                val sock = serverSocket?.accept() // blocking until client connects
                serverSocket?.close()
                socket = sock
                sock?.let {
                    _state.value = BtState.Connected(it.remoteDevice)
                    listenIncoming(it)
                } ?: run {
                    _state.value = BtState.Error("Server accept returned null")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Server error", e)
                _state.value = BtState.Error("Server exception: ${e.message}")
            }
        }
    }

    // ---------- Client (join) ----------
    @SuppressLint("MissingPermission")
    fun startScan(context: Context) {
        if (adapter == null) {
            _state.value = BtState.Error("No Bluetooth adapter")
            return
        }
        stopScan(context)
        discovered.clear()

        // Preload bonded devices so user can tap immediately if already paired
        adapter?.bondedDevices?.forEach { d -> discovered.add(d) }
        _state.value = BtState.Scanning(discovered.toList())

        val filter = IntentFilter(BluetoothDevice.ACTION_FOUND).apply {
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }
        context.registerReceiver(scanReceiver, filter)
        scanReceiverRegistered = true
        adapter!!.startDiscovery()
        // As devices are found, _state will be updated from the receiver.
    }

    @SuppressLint("MissingPermission")
    fun stopScan(context: Context) {
        try {
            if (scanReceiverRegistered) {
                context.unregisterReceiver(scanReceiver)
            }
        } catch (_: Exception) {}
        scanReceiverRegistered = false
        if (adapter?.isDiscovering == true) adapter?.cancelDiscovery()
    }

    private val scanReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    val device: BluetoothDevice? =
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    device?.let {
                        discovered.add(it)
                        _state.value = BtState.Scanning(discovered.toList())
                    }
                }
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    // keep current list
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun connectTo(device: BluetoothDevice) {
        stopAll()
        isServer = false
        _state.value = BtState.Connecting(device)
        appScope.launch {
            try {
                val sock = device.createInsecureRfcommSocketToServiceRecord(BtConstants.APP_UUID)
                adapter?.cancelDiscovery()
                sock.connect()
                socket = sock
                _state.value = BtState.Connected(device)
                listenIncoming(sock)
            } catch (e: Exception) {
                Log.e(TAG, "Connect error", e)
                _state.value = BtState.Error("Connect exception: ${e.message}")
            }
        }
    }

    // ---------- I/O ----------
    private fun listenIncoming(sock: BluetoothSocket) {
        appScope.launch {
            val input = sock.inputStream
            val buf = ByteArray(8192)
            val sb = StringBuilder()
            try {
                while (true) {
                    val n = input.read(buf)
                    if (n <= 0) break
                    sb.append(String(buf, 0, n, Charsets.UTF_8))
                    // Messages are newline-delimited JSON
                    var idx = sb.indexOf("\n")
                    while (idx >= 0) {
                        val chunk = sb.substring(0, idx)
                        sb.delete(0, idx + 1)
                        runCatching { JSONObject(chunk) }
                            .onSuccess { _inboundJson.tryEmit(it) }
                        idx = sb.indexOf("\n")
                    }
                }
            } catch (e: IOException) {
                Log.e(TAG, "Read loop ended", e)
            } finally {
                close()
            }
        }
    }

    fun send(json: JSONObject) {
        appScope.launch {
            try {
                val out = socket?.outputStream ?: return@launch
                val payload = json.toString() + "\n"  // newline-delimited framing
                out.write(payload.toByteArray(Charsets.UTF_8))
                out.flush()
            } catch (e: IOException) {
                Log.e(TAG, "send failed", e)
                _state.value = BtState.Error("Send failed: ${e.message}")
                close()
            }
        }
    }

    fun stopAll() {
        appScope.coroutineContext.cancelChildren()
        appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        close()
        _state.value = BtState.Idle
    }

    private fun close() {
        try { socket?.close() } catch (_: Exception) {}
        try { serverSocket?.close() } catch (_: Exception) {}
        socket = null
        serverSocket = null
    }
}
