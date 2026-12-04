package com.srilakshmikanthanp.clipbird.ui.about.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.srilakshmikanthanp.clipbird.update.UpdateState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun UpdateBanner(
  modifier: Modifier = Modifier,
  viewModel: UpdateViewModel = koinViewModel(),
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val uriHandler = LocalUriHandler.current
  val current = (state as? UpdateState.Available)?.release ?: return
  val containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)

  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    ListItem(
      leadingContent = {
        Icon(
          imageVector = Icons.Outlined.SystemUpdate,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      headlineContent = {
        Text(
          text = "Update available",
          style = MaterialTheme.typography.titleSmall,
        )
      },
      supportingContent = {
        Text(
          text = "Version ${current.version}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      trailingContent = {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(onClick = { uriHandler.openUri(current.releaseUrl) }) { Text("What's new") }
          FilledTonalButton(onClick = { uriHandler.openUri(current.assetUrl) }) { Text("Download") }
        }
      },
      colors = ListItemDefaults.colors(containerColor = containerColor),
    )
  }
}
