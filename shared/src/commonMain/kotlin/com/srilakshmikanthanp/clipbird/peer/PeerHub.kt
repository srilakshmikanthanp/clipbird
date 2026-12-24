package com.srilakshmikanthanp.clipbird.peer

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

open class PeerHub<P: PairedDevice>(
  private val pairedDeviceService: PairedDeviceService<P>,
  private val scope: CoroutineScope
) {
  private val packetInterceptor = PacketInterceptors(PacketExpiry(), PacketDeduplicator(), PacketReRouter(::channels))
  private val connectionManager = ConnectionManager(packetInterceptor, ::onPacket)
  private val transferTracker = TransferTracker(scope)
  private val packetBroadcaster = PacketBroadcaster(connectionManager, transferTracker)
  private var hubScope: CoroutineScope? = null
  private var hubJob: Job? = null
  private val sendMutex = Mutex()

  val devices: StateFlow<List<PairedDevice>> = connectionManager.connections
    .map { connections -> connections.values.map { it.device } }
    .stateIn(scope, SharingStarted.Eagerly, emptyList())

  val transfers = transferTracker.deviceTransfers
  val isSending = transferTracker.isActive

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

  suspend fun sendClipboard(clipboardContent: ClipboardContent): Unit = sendMutex.withLock {
    if (clipboardContent == ClipboardContent.Empty) return
    packetBroadcaster.broadcast(ClipboardSyncingPacket.create(clipboardContent))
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
}
