package com.srilakshmikanthanp.clipbird.ui.about.update

import com.srilakshmikanthanp.clipbird.update.UpdateRepository
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.Module

@Module
class UpdateUiModule {
  @KoinViewModel
  fun updateViewModel(repository: UpdateRepository): UpdateViewModel = UpdateViewModel(repository)
}
