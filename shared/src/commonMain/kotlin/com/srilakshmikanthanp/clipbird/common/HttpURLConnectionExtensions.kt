package com.srilakshmikanthanp.clipbird.common

import java.net.HttpURLConnection

inline fun <R> HttpURLConnection.use(block: (HttpURLConnection) -> R): R {
  try {
    return block(this)
  } finally {
    disconnect()
  }
}
