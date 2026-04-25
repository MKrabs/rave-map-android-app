package de.mkrabs.ravemap.ui.listeners.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.mkrabs.ravemap.domain.model.ListenerConfig
import de.mkrabs.ravemap.util.rememberAppIcon

@Composable
fun AppIconCarousel(
    listeners: List<ListenerConfig>,
    onListenerClick: (ListenerConfig) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(listeners, key = { it.id }) { config ->
            AppIconItem(
                config = config,
                onClick = { onListenerClick(config) },
            )
        }
    }
}

@Composable
private fun AppIconItem(
    config: ListenerConfig,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon: ImageBitmap? = rememberAppIcon(config.packageName)

    Column(
        modifier = modifier
            .width(64.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = config.appName,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
            )
        } else {
            // Placeholder circle
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .then(
                        Modifier.clickable(enabled = false, onClick = {})
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = config.appName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        Text(
            text = config.appName,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
