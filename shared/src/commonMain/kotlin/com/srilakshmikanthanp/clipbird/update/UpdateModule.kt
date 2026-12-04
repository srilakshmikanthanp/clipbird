package com.srilakshmikanthanp.clipbird.update

import com.srilakshmikanthanp.clipbird.AppConstants
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class UpdateModule {
  @Single
  fun releaseClient(): ClipbirdReleaseClient = GitHubReleaseClient(AppConstants.APP_LATEST_RELEASE_API)

  @Single
  fun updateRepository(client: ClipbirdReleaseClient): UpdateRepository = UpdateRepository(client)

  @Single
  fun updateCheckJob(repository: UpdateRepository): UpdateCheckJob = UpdateCheckJob(repository)
}
