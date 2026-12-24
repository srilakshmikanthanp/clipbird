package com.srilakshmikanthanp.clipbird.peer

import co.touchlab.kermit.Logger
import com.srilakshmikanthanp.clipbird.packet.Packet
import com.srilakshmikanthanp.clipbird.packet.sendPacket
import kotlin.coroutines.cancellation.CancellationException

class PacketBroadcaster(
  private val connectionManager: ConnectionManager,
  private val transferTracker: TransferTracker,
) {
  private suspend fun send(packet: Packet, connection: PeerConnection, transfer: Transfer) {
    try {
      connection.channel.sendPacket(packet) { current, total -> transfer.update(connection.device, TransferState.Progress(current, total)) }
      transfer.update(connection.device, TransferState.Success)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Logger.w("Failed to send packet to ${connection.device.name}: ${e.message}", e, TAG)
      transfer.update(connection.device, TransferState.Failure(e))
    }
  }

  suspend fun broadcast(packet: Packet) {
    val connections = connectionManager.connections.value.values
    transferTracker.begin(connections.map { it.device }).use { transfer ->
      connections.forEach { send(packet, it, transfer) }
    }
  }

  companion object {
    const val TAG = "PacketBroadcaster"
  }
}
