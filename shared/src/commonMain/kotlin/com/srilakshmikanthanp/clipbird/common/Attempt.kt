package com.srilakshmikanthanp.clipbird.common

import kotlin.coroutines.cancellation.CancellationException

inline fun <T> attempt(
  onError: (Exception) -> T,
  rethrowIf: (Exception) -> Boolean = { it is CancellationException },
  block: () -> T,
): T {
  return try {
    block()
  } catch (e: Exception) {
    if (rethrowIf(e)) throw e
    onError(e)
  }
}
