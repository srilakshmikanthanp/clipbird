package com.srilakshmikanthanp.clipbird.update

import co.touchlab.kermit.Logger
import com.srilakshmikanthanp.clipbird.AppConstants
import dev.nucleusframework.notification.common.NotificationHandle
import dev.nucleusframework.notification.common.NotificationManager
import dev.nucleusframework.notification.common.NotificationResult
import dev.nucleusframework.notification.common.notification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.awt.Desktop
import java.net.URI

class UpdateNotificationManager : KoinComponent {
  private val logger = Logger.withTag("UpdateNotificationManager")
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private val updateRepository: UpdateRepository by inject()
  private var handle: NotificationHandle? = null

  private fun open(url: String) {
    runCatching { Desktop.getDesktop().browse(URI(url)) }.onFailure { logger.w(it) { "Could not open $url" } }
  }

  private fun show(update: ClipbirdRelease) {
    val notification = notification(
      title = "${AppConstants.APP_NAME} ${update.version} is available",
      message = "Download the update to get the latest version.",
      onActivated = { open(update.assetUrl) },
    ) {
      button("What's new") { open(update.releaseUrl) }
      button("Download") { open(update.assetUrl) }
    }

    val result = notification.send()

    if (result !is NotificationResult.Success) {
      logger.w { "Notification failed: ${(result as? NotificationResult.Failure)?.reason}" }
      return
    }

    handle?.dismiss()
    handle = result.handle
  }

  fun start() {
    NotificationManager.initialize()
    scope.launch { updateRepository.availableUpdates.collect { show(it) } }
  }

  fun stop() {
    scope.cancel()
    handle?.dismiss()
  }
}
