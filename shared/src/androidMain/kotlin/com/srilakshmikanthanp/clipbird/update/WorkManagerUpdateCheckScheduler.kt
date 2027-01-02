package com.srilakshmikanthanp.clipbird.update

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import kotlin.time.Duration

class WorkManagerUpdateCheckScheduler(
  context: Context,
  private val interval: Duration,
) : UpdateCheckScheduler {
  private val workManager = WorkManager.getInstance(context)

  override fun start() {
    val constraints = Constraints.Builder()
      .setRequiredNetworkType(NetworkType.CONNECTED)
      .build()

    val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(
      interval.inWholeMinutes,
      TimeUnit.MINUTES
    ) .setConstraints(constraints)
      .build()

    workManager.enqueueUniquePeriodicWork(
      WORK_NAME,
      ExistingPeriodicWorkPolicy.UPDATE,
      request
    )
  }

  override fun stop() {
    workManager.cancelUniqueWork(WORK_NAME)
  }

  private companion object {
    const val WORK_NAME = "update-check"
  }
}
