package com.srilakshmikanthanp.clipbird.update

import com.srilakshmikanthanp.clipbird.AppConstants
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class UpdatePlatformModule {
  @Single
  fun updateCheckScheduler(repository: UpdateRepository): UpdateCheckScheduler = CoroutineUpdateCheckScheduler(repository, AppConstants.UPDATE_CHECK_INTERVAL)
}
