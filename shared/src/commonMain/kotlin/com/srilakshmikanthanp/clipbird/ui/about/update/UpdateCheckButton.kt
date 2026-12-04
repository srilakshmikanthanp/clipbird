package com.srilakshmikanthanp.clipbird.ui.about.update

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.srilakshmikanthanp.clipbird.update.UpdateState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun UpdateCheckButton(viewModel: UpdateViewModel = koinViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()

  TextButton(
    onClick = viewModel::checkForUpdates,
    enabled = state != UpdateState.Checking,
  ) {
    if (state == UpdateState.Checking) {
      CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
      Spacer(modifier = Modifier.size(8.dp))
    }
    Text(
      when (state) {
        UpdateState.Idle, is UpdateState.Available -> "Check for updates"
        UpdateState.Checking -> "Checking for updates…"
        UpdateState.UpToDate -> "You're up to date · Check again"
        is UpdateState.Failed -> "Couldn't check for updates · Retry"
      }
    )
  }
}
