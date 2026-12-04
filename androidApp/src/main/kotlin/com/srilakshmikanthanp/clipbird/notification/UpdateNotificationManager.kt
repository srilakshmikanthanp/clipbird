package com.srilakshmikanthanp.clipbird.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import com.srilakshmikanthanp.clipbird.R
import com.srilakshmikanthanp.clipbird.update.ClipbirdRelease
import com.srilakshmikanthanp.clipbird.update.UpdateRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class UpdateNotificationManager(
  private val context: Context,
  private val updateRepository: UpdateRepository,
  private val scope: CoroutineScope,
) {
  private val notificationManager = context.getSystemService(NotificationManager::class.java)
  private var job: Job? = null

  private fun viewPendingIntent(url: String, requestCode: Int): PendingIntent {
    val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
    return PendingIntent.getActivity(
      context,
      requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  private fun show(update: ClipbirdRelease) {
    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_launcher_foreground)
      .setContentTitle("Clipbird ${update.version} is available")
      .setContentText("Tap to download the update")
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setAutoCancel(true)
      .setContentIntent(viewPendingIntent(update.assetUrl, REQUEST_DOWNLOAD))
      .addAction(0, "Download", viewPendingIntent(update.assetUrl, REQUEST_DOWNLOAD))
      .addAction(0, "What's new", viewPendingIntent(update.releaseUrl, REQUEST_RELEASE))
      .build()

    notificationManager.notify(NOTIFICATION_ID, notification)
  }

  fun start() {
    if (job?.isActive == true) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(CHANNEL_ID, "Updates", NotificationManager.IMPORTANCE_DEFAULT).apply { description = "New Clipbird versions" }
      notificationManager.createNotificationChannel(channel)
    }
    job = scope.launch {
      updateRepository.availableUpdates.collect { show(it) }
    }
  }

  fun stop() {
    job?.cancel()
    job = null
  }

  companion object {
    private const val REQUEST_DOWNLOAD = 10
    private const val REQUEST_RELEASE = 11
    const val CHANNEL_ID = "updates"
    const val NOTIFICATION_ID = 3
  }
}
