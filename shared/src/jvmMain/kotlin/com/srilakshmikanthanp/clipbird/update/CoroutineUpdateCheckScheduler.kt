package com.srilakshmikanthanp.clipbird.update

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration

class CoroutineUpdateCheckScheduler(
  private val repository: UpdateRepository,
  private val interval: Duration,
) : UpdateCheckScheduler {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private var job: Job? = null

  private suspend fun run() {
    while (currentCoroutineContext().isActive) {
      repository.check()
      delay(interval)
    }
  }

  @Synchronized
  override fun start() {
    if (job?.isActive == true) return
    job = scope.launch { run() }
  }

  @Synchronized
  override fun stop() {
    job?.cancel()
    job = null
  }
}
