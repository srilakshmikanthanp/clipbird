package com.srilakshmikanthanp.clipbird

import co.touchlab.kermit.Logger
import com.srilakshmikanthanp.clipbird.clipboard.ClipboardModule
import com.srilakshmikanthanp.clipbird.common.CoreModule
import com.srilakshmikanthanp.clipbird.database.DatabaseModule
import com.srilakshmikanthanp.clipbird.database.DatabasePlatformModule
import com.srilakshmikanthanp.clipbird.clipboard.ClipboardPlatformModule
import com.srilakshmikanthanp.clipbird.ffi.bindings.Clipbird
import com.srilakshmikanthanp.clipbird.ffi.loader.NativeClipbirdLoader
import com.srilakshmikanthanp.clipbird.ffi.log.LogHandle
import com.srilakshmikanthanp.clipbird.advertiser.AdvertiserModule
import com.srilakshmikanthanp.clipbird.discoverer.DiscovererModule
import com.srilakshmikanthanp.clipbird.io.bluetooth.BluetoothPlatformModule
import com.srilakshmikanthanp.clipbird.pairing.PairingModule
import com.srilakshmikanthanp.clipbird.peer.PeerModule
import com.srilakshmikanthanp.clipbird.peer.client.ClipbirdClientModule
import com.srilakshmikanthanp.clipbird.peer.server.ClipbirdServerModule
import com.srilakshmikanthanp.clipbird.ui.about.AboutModule
import com.srilakshmikanthanp.clipbird.ui.device.DeviceModule
import com.srilakshmikanthanp.clipbird.ui.history.HistoryModule
import com.srilakshmikanthanp.clipbird.ui.trust.TrustModule
import com.srilakshmikanthanp.clipbird.ui.about.update.UpdateUiModule
import com.srilakshmikanthanp.clipbird.update.UpdateModule
import com.srilakshmikanthanp.clipbird.update.UpdatePlatformModule
import org.koin.core.context.startKoin
import org.koin.ksp.generated.module

fun initKoin() {
  val nativeLogger = Logger.withTag("NativeClipbird")

  NativeClipbirdLoader.load()

  LogHandle.setCallback { level, message ->
    when (level) {
      Clipbird.CLIPBIRD_LOG_LEVEL_TRACE() -> nativeLogger.v { message }
      Clipbird.CLIPBIRD_LOG_LEVEL_DEBUG() -> nativeLogger.d { message }
      Clipbird.CLIPBIRD_LOG_LEVEL_INFO() -> nativeLogger.i { message }
      Clipbird.CLIPBIRD_LOG_LEVEL_WARNING() -> nativeLogger.w { message }
      Clipbird.CLIPBIRD_LOG_LEVEL_ERROR() -> nativeLogger.e { message }
      Clipbird.CLIPBIRD_LOG_LEVEL_FATAL() -> nativeLogger.e { message }
    }
  }

  startKoin {
    modules(
      CoreModule().module,
      DatabaseModule().module,
      DatabasePlatformModule().module,
      PairingModule().module,
      DeviceModule().module,
      HistoryModule().module,
      TrustModule().module,
      AboutModule().module,
      UpdateUiModule().module,
      ClipboardModule().module,
      ClipboardPlatformModule().module,
      BluetoothPlatformModule().module,
      AdvertiserModule().module,
      DiscovererModule().module,
      ClipbirdServerModule().module,
      ClipbirdClientModule().module,
      PeerModule().module,
      UpdateModule().module,
      UpdatePlatformModule().module,
      AppModule().module
    )
  }
}
