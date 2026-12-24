package com.srilakshmikanthanp.clipbird.peer

import co.touchlab.kermit.Logger
import com.srilakshmikanthanp.clipbird.clipboard.ClipboardContent
import com.srilakshmikanthanp.clipbird.io.Channel
import com.srilakshmikanthanp.clipbird.packet.*
import com.srilakshmikanthanp.clipbird.packet.ErrorPacket.ErrorCode
import com.srilakshmikanthanp.clipbird.packet.interceptor.PacketDeduplicator
import com.srilakshmikanthanp.clipbird.packet.interceptor.PacketExpiry
import com.srilakshmikanthanp.clipbird.packet.interceptor.PacketInterceptors
import com.srilakshmikanthanp.clipbird.packet.interceptor.PacketReRouter
import com.srilakshmikanthanp.clipbird.pairing.PairedDevice
import com.srilakshmikanthanp.clipbird.pairing.PairedDeviceService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.cancellation.CancellationException

open class PeerHub<P: PairedDevice>(
  private val pairedDeviceService: PairedDeviceService<P>,
  private val scope: CoroutineScope
) {
  private val packetInterceptor = PacketInterceptors(PacketExpiry(), PacketDeduplicator(), PacketReRouter(::channels))
  private val connectionManager = ConnectionManager(packetInterceptor, ::onPacket)
  private var hubScope: CoroutineScope? = null
  private var hubJob: Job? = null
  private val sendMutex = Mutex()

  val devices: StateFlow<List<PairedDevice>> = connectionManager.connections
    .map { connections -> connections.values.map { it.device } }
    .stateIn(scope, SharingStarted.Eagerly, emptyList())

  private val _deviceTransfers = MutableStateFlow<Map<ULong, DeviceTransfer>>(emptyMap())
  val deviceTransfers: StateFlow<Map<ULong, DeviceTransfer>> = _deviceTransfers.asStateFlow()

  val isSending: StateFlow<Boolean> = _deviceTransfers.map { transfers ->
    transfers.values.any { it.state is TransferState.Progress }
  }.stateIn(
    scope,
    SharingStarted.Eagerly,
    false
  )

  private val _clipboard = MutableSharedFlow<ClipboardContent>()
  val clipboard: Flow<ClipboardContent> = _clipboard.asSharedFlow()

  private suspend fun onClipboardPacket(packet: ClipboardSyncingPacket) {
    if (packet.content.items.isNotEmpty()) {
      _clipboard.emit(packet.content)
    }
  }

  private suspend fun onPacket(packet: Packet) {
    when (packet) {
      is ClipboardSyncingPacket -> onClipboardPacket(packet)
      else -> throw PeerException(ErrorCode.INVALID_PACKET, "Invalid packet")
    }
  }

  private suspend fun observePaired() {
    pairedDeviceService.getAll().map { it.toSet() }.collect { paired ->
      connectionManager.connections.value.keys.filter { it !in paired }.forEach(connectionManager::remove)
    }
  }

  private fun channels(): List<Channel> {
    return connectionManager.connections.value.values.map { it.channel }
  }

  private suspend fun sendTo(connection: PeerConnection, packet: Packet) {
    val setDeviceTransfer = { device: PairedDevice, state: TransferState ->
      _deviceTransfers.update { it + (device.id to DeviceTransfer(device, state)) }
    }
    try {
      connection.channel.sendPacket(packet) { p, t -> setDeviceTransfer(connection.device, TransferState.Progress(p, t)) }
      setDeviceTransfer(connection.device, TransferState.Success)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Logger.w("Failed to send clipboard to ${connection.device.name}: ${e.message}", e, TAG)
      setDeviceTransfer(connection.device, TransferState.Failure(e))
    }
  }

  suspend fun sendClipboard(clipboardContent: ClipboardContent): Unit = sendMutex.withLock {
    if (clipboardContent == ClipboardContent.Empty) return

    val connections = connectionManager.connections.value.values

    _deviceTransfers.value = connections.associate {
      it.device.id to DeviceTransfer(it.device, TransferState.Progress(0, 0))
    }

    try {
      val packet = ClipboardSyncingPacket.create(clipboardContent)
      connections.forEach { sendTo(it, packet) }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Logger.e("Failed to send clipboard: ${e.message}", e, TAG)
    } finally {
      _deviceTransfers.update { transfers ->
        transfers.mapValues { (_, transfer) ->
          if (transfer.state is TransferState.Progress) transfer.copy(state = TransferState.Failure()) else transfer
        }
      }
    }
  }

  fun consume(connection: PeerConnection) {
    val scope = checkNotNull(hubScope) { "PeerHub is not running" }
    scope.launch(start = CoroutineStart.UNDISPATCHED) { connectionManager.handle(connection) }
  }

  fun isConnected(device: PairedDevice): Boolean {
    return device in connectionManager
  }

  fun start() {
    if (hubJob?.isActive == true) return
    val supervisorJob = SupervisorJob(scope.coroutineContext[Job])
    hubJob = supervisorJob
    hubScope = CoroutineScope(scope.coroutineContext + supervisorJob).also { it.launch { observePaired() } }
  }

  fun stop() {
    val job = hubJob
    hubScope = null
    hubJob = null
    connectionManager.removeAll()
    runBlocking { job?.cancelAndJoin() }
  }

  companion object {
    const val TAG = "PeerHub"
  }
}
