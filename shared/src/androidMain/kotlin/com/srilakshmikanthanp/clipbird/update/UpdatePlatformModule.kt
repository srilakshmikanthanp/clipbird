package com.srilakshmikanthanp.clipbird.update

import android.content.Context
import com.srilakshmikanthanp.clipbird.AppConstants
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class UpdatePlatformModule {
  @Single
  fun updateCheckScheduler(context: Context): UpdateCheckScheduler = WorkManagerUpdateCheckScheduler(context, AppConstants.UPDATE_CHECK_INTERVAL)
}
