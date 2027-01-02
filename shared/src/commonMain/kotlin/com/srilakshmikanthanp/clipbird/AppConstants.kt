package com.srilakshmikanthanp.clipbird

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

object AppConstants {
  val CLIPBOARD_MAX_SIZE: Int get() = BuildKonfig.CLIPBOARD_MAX_SIZE
  val APP_NAME: String get() = BuildKonfig.APP_NAME
  val APP_PACKAGE_NAME: String get() = BuildKonfig.APP_PACKAGE_NAME
  val APP_DESCRIPTION: String get() = BuildKonfig.APP_DESCRIPTION
  val APP_VERSION: String get() = BuildKonfig.APP_VERSION
  val APP_HOMEPAGE: String get() = BuildKonfig.APP_HOMEPAGE
  val APP_SOURCE_PAGE: String get() = BuildKonfig.APP_SOURCE_PAGE
  val APP_LATEST_RELEASE_API: String get() = BuildKonfig.APP_LATEST_RELEASE_API
  val APP_ISSUES_PAGE: String get() = BuildKonfig.APP_ISSUES_PAGE
  val APP_DONATE_PAGE: String get() = BuildKonfig.APP_DONATE_PAGE
  val APP_COMMIT_ID: String get() = BuildKonfig.APP_COMMIT_ID
  val UPDATE_CHECK_INTERVAL: Duration = 6.hours
}
