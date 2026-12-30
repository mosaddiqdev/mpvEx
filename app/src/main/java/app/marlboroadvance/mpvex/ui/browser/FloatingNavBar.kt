package app.marlboroadvance.mpvex.ui.browser

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val tabs = listOf(
  "Library" to Icons.Outlined.Folder,
  "Recents" to Icons.Filled.History,
  "Playlists" to Icons.AutoMirrored.Filled.PlaylistPlay,
  "Network" to Icons.Filled.Language,
)

// Every tab uses these two widths, so the bar as a whole never changes size.
private val SelectedWidth = 128.dp
private val IdleWidth = 52.dp

/** Compact floating navigation. Only the selected tab shows its label. */
@Composable
fun FloatingNavBar(
  selectedTab: Int,
  onSelect: (Int) -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(bottom = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Row(
        modifier = Modifier.padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        tabs.forEachIndexed { index, (label, icon) ->
          val selected = index == selectedTab
          // One shared spring: what one tab gains, another loses at the same rate.
          val width by animateDpAsState(
            targetValue = if (selected) SelectedWidth else IdleWidth,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, visibilityThreshold = Dp.VisibilityThreshold),
            label = "tab_width",
          )
          val background by animateColorAsState(
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
            label = "tab_background",
          )
          val content by animateColorAsState(
            if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            label = "tab_content",
          )
          val labelAlpha by animateFloatAsState(
            if (selected) 1f else 0f,
            animationSpec = tween(200),
            label = "tab_label",
          )
          Row(
            modifier = Modifier
              .width(width)
              .height(48.dp)
              .clip(CircleShape)
              .background(background)
              .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) }),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(icon, contentDescription = if (selected) null else label, tint = content)
            if (selected) {
              Spacer(Modifier.width(8.dp))
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = content,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                modifier = Modifier.graphicsLayer { alpha = labelAlpha },
              )
            }
          }
        }
      }
    }
  }
}

private val Dp.Companion.VisibilityThreshold: Dp get() = 0.1.dp
