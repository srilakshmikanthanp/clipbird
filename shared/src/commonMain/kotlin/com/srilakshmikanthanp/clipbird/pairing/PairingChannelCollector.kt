package com.srilakshmikanthanp.clipbird.pairing

import co.touchlab.kermit.Logger
import com.srilakshmikanthanp.clipbird.common.attempt
import com.srilakshmikanthanp.clipbird.io.Channel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.use

open class PairingChannelCollector<PC: PairingCandidate, P: PairedDevice, C: Channel>(
  private val pairingServer : PairingServer<C>,
  private val service: PairingService<PC, P, C>,
  private val scope: CoroutineScope,
) {
  private var job: Job? = null

  private suspend fun doCollect() {
    pairingServer.channels.collect { channel ->
      attempt(onError = { Logger.e("Failed to pair channel", it) }) { channel.use { service.pair(it) } }
    }
  }

  fun start() {
    if (job?.isActive == true) return
    job = scope.launch { doCollect() }
  }

  fun stop() {
    val j = job
    job = null
    j?.cancel()
    runBlocking { j?.join() }
  }
}
