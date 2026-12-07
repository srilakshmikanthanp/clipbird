package com.srilakshmikanthanp.clipbird.ui.about.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalFlexBoxApi
import androidx.compose.foundation.layout.FlexAlignItems
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxConfig
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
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

@OptIn(ExperimentalFlexBoxApi::class)
private val BannerFlexConfig = FlexBoxConfig {
  wrap(FlexWrap.Wrap)
  alignItems(FlexAlignItems.Center)
  gap(8.dp)
}

@OptIn(ExperimentalFlexBoxApi::class)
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
    FlexBox(
      config = BannerFlexConfig,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.flex { grow(1f); shrink(0f) },
      ) {
        Icon(
          imageVector = Icons.Outlined.SystemUpdate,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Column {
          Text(
            text = "Update available",
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            text = "Version ${current.version}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.flex { grow(1f); shrink(0f) },
      ) {
        TextButton(onClick = { uriHandler.openUri(current.releaseUrl) }) { Text("What's new", softWrap = false) }
        FilledTonalButton(onClick = { uriHandler.openUri(current.assetUrl) }) { Text("Download", softWrap = false) }
      }
    }
  }
}
