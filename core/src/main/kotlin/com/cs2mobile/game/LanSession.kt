package com.cs2mobile.game

import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread

/**
 * Small UDP LAN transport foundation.
 * Host-authoritative game simulation and voice transport are intentionally not claimed here.
 * Clients can send JOIN and periodic STATE messages to a host on the same Wi-Fi network.
 */
class LanSession {
    data class Peer(val address: InetAddress, val port: Int, @Volatile var lastSeen: Long)

    @Volatile var running = false
        private set
    @Volatile var isHost = false
        private set
    @Volatile var status: String = "Offline"
        private set
    @Volatile var playerCount: Int = 1
        private set

    private var socket: DatagramSocket? = null
    private var receiver: Thread? = null
    private var hostAddress: InetAddress? = null
    private val peers = ConcurrentHashMap<String, Peer>()
    private val port = 27960

    @Synchronized fun host() {
        stop()
        try {
            socket = DatagramSocket(port)
            socket?.broadcast = true
            running = true
            isHost = true
            status = "Hosting UDP :$port"
            startReceiver()
        } catch (e: Exception) {
            status = "Host error: ${e.message}"
            stop()
        }
    }

    @Synchronized fun join(ip: String) {
        stop()
        try {
            hostAddress = InetAddress.getByName(ip.trim())
            socket = DatagramSocket()
            running = true
            isHost = false
            status = "Connecting to $ip:$port"
            send("JOIN|CS2MOBILE|1")
            startReceiver()
        } catch (e: Exception) {
            status = "Join error: ${e.message}"
            stop()
        }
    }

    fun sendState(x: Float, y: Float, z: Float, yaw: Float) {
        if (!running || isHost) return
        send("STATE|$x|$y|$z|$yaw")
    }

    private fun send(message: String) {
        try {
            val target = hostAddress ?: return
            val bytes = message.toByteArray(StandardCharsets.UTF_8)
            socket?.send(DatagramPacket(bytes, bytes.size, target, port))
        } catch (_: Exception) { }
    }

    private fun startReceiver() {
        receiver = thread(name = "cs2-lan-receiver", isDaemon = true) {
            val buffer = ByteArray(1024)
            while (running) {
                try {
                    val packet = DatagramPacket(buffer, buffer.size)
                    socket?.soTimeout = 700
                    socket?.receive(packet)
                    val msg = String(packet.data, packet.offset, packet.length, StandardCharsets.UTF_8)
                    if (isHost && msg.startsWith("JOIN|")) {
                        val key = packet.address.hostAddress + ":" + packet.port
                        peers[key] = Peer(packet.address, packet.port, System.currentTimeMillis())
                        playerCount = (peers.size + 1).coerceAtMost(10)
                        val ack = "WELCOME|CS2MOBILE|$playerCount".toByteArray(StandardCharsets.UTF_8)
                        socket?.send(DatagramPacket(ack, ack.size, packet.address, packet.port))
                        status = "Host: $playerCount / 10 connected"
                    } else if (!isHost && msg.startsWith("WELCOME|")) {
                        status = "Connected to host"
                    }
                } catch (_: java.net.SocketTimeoutException) {
                    // Keep the receiver responsive to stop requests.
                } catch (e: Exception) {
                    if (running) status = "Network: ${e.message}"
                }
            }
        }
    }

    @Synchronized fun stop() {
        running = false
        try { socket?.close() } catch (_: Exception) { }
        socket = null
        hostAddress = null
        peers.clear()
        playerCount = 1
        isHost = false
        status = "Offline"
    }
}
