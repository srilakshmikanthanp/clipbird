package com.srilakshmikanthanp.clipbird.peer

import co.touchlab.kermit.Logger
import com.srilakshmikanthanp.clipbird.common.attempt
import com.srilakshmikanthanp.clipbird.common.closeQuietly
import com.srilakshmikanthanp.clipbird.packet.Packet
import com.srilakshmikanthanp.clipbird.packet.interceptor.PacketInterceptor
import com.srilakshmikanthanp.clipbird.packet.readPackets
import com.srilakshmikanthanp.clipbird.packet.sendPacket
import com.srilakshmikanthanp.clipbird.pairing.PairedDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class ConnectionManager(
  private val interceptor: PacketInterceptor,
  private val onPacket: suspend (Packet) -> Unit,
) {
  private val _connections = MutableStateFlow<Map<PairedDevice, PeerConnection>>(emptyMap())
  val connections: StateFlow<Map<PairedDevice, PeerConnection>> = _connections.asStateFlow()

  private suspend fun readPackets(connection: PeerConnection) {
    try {
      connection.channel.readPackets(interceptor).collect(onPacket)
    } catch (e: CancellationException) {
      throw e
    } catch (e: PeerException) {
      attempt(onError = { Logger.w("Failed to send error to ${connection.device.name}: ${it.message}", it, TAG) }) { connection.channel.sendPacket(e.toErrorPacket()) }
    } catch (e: IOException) {
      Logger.i("Connection to ${connection.device.name} closed: ${e.message}", null, TAG)
    } catch (e: Exception) {
      Logger.e("Error while reading packets from ${connection.device.name}: ${e.message}", e, TAG)
    }
  }

  private fun register(connection: PeerConnection): PeerConnection? {
    val before = _connections.getAndUpdate { connections ->
      val previous = connections[connection.device]
      if (connection.replaces(previous)) {
        connections + (connection.device to connection)
      } else {
        connections
      }
    }

    return before[connection.device]
  }

  private fun unregister(connection: PeerConnection) {
    _connections.update { if (it[connection.device] === connection) it - connection.device else it }
  }

  suspend fun handle(connection: PeerConnection) {
    try {
      val previous = register(connection)
      if (!connection.replaces(previous)) {
        Logger.i("Dropping duplicate connection for ${connection.device.name}", null, TAG)
        return
      }
      previous?.closeQuietly()
      readPackets(connection)
    } finally {
      unregister(connection)
      connection.closeQuietly()
    }
  }

  operator fun contains(device: PairedDevice): Boolean {
    return device in _connections.value
  }

  fun remove(device: PairedDevice) {
    _connections.value[device]?.let {
      unregister(it)
      it.closeQuietly()
    }
  }

  fun removeAll() {
    _connections.value.keys.forEach(::remove)
  }

  companion object {
    const val TAG = "ConnectionManager"
  }
}
