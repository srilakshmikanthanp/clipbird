package com.srilakshmikanthanp.clipbird.update

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class UpdateCheckWorker(
  context: Context,
  params: WorkerParameters,
) : CoroutineWorker(context, params), KoinComponent {
  private val updateRepository: UpdateRepository by inject()

  override suspend fun doWork(): Result {
    return if (updateRepository.check() is UpdateState.Failed) Result.retry() else Result.success()
  }
}
