package app.marlboroadvance.mpvex.ui.browser.folderlist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.domain.media.model.Video
import app.marlboroadvance.mpvex.domain.media.model.VideoFolder
import app.marlboroadvance.mpvex.domain.thumbnail.ThumbnailRepository
import app.marlboroadvance.mpvex.repository.MediaFileRepository
import app.marlboroadvance.mpvex.utils.history.RecentlyPlayedOps
import app.marlboroadvance.mpvex.utils.media.MediaUtils
import org.koin.compose.koinInject

private val previewCache = java.util.concurrent.ConcurrentHashMap<String, List<Video>>()

@Composable
private fun VideoThumb(video: Video?, modifier: Modifier) {
  val repository = koinInject<ThumbnailRepository>()
  val bitmap by produceState<android.graphics.Bitmap?>(null, video?.path) {
    value = video?.let { runCatching { repository.getThumbnail(it, 480, 270) }.getOrNull() }
  }
  Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
    bitmap?.let {
      Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
  }
}

/** Search bar, resume row and section title above the folder grid. */
@Composable
fun HomeHeader(
  folders: List<VideoFolder>,
  onSearch: () -> Unit,
) {
  val context = LocalContext.current
  val recent by produceState(emptyList<Video>(), folders) {
    value = runCatching {
      val videos = MediaFileRepository
        .getVideosForBuckets(context, folders.map { it.bucketId }.toSet())
        .associateBy { it.path }
      RecentlyPlayedOps.getRecentlyPlayed(20)
        .mapNotNull { videos[it.filePath] }
        .distinctBy { it.path }
        .take(6)
    }.getOrDefault(emptyList())
  }

  Column(
    modifier = Modifier.padding(horizontal = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceContainer)
        .clickable(onClick = onSearch)
        .padding(horizontal = 18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
      Text("Search videos and folders", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    if (recent.isNotEmpty()) {
      Text("Continue watching", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        recent.forEach { video ->
          Column(
            modifier = Modifier
              .width(236.dp)
              .clickable { MediaUtils.playFile(video, context, "recently_played_button") },
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            VideoThumb(video, Modifier.size(236.dp, 132.dp).clip(RoundedCornerShape(14.dp)))
            Text(
              video.displayName,
              style = MaterialTheme.typography.titleSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    Text("Folders", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
  }
}

/** Folder tile with a preview of up to three of its videos. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderTile(
  folder: VideoFolder,
  isSelected: Boolean,
  isRecentlyPlayed: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onThumbClick: () -> Unit,
  newVideoCount: Int,
  isGridMode: Boolean,
) {
  val context = LocalContext.current
  val videos by produceState(previewCache[folder.bucketId].orEmpty(), folder.bucketId, folder.videoCount) {
    value = runCatching {
      MediaFileRepository.getVideosInFolder(context, folder.bucketId).take(3)
    }.getOrDefault(emptyList())
    previewCache[folder.bucketId] = value
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .combinedClickable(onClick = onClick, onLongClick = onLongClick)
      .padding(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1.7f)
        .clip(RoundedCornerShape(14.dp))
        .combinedClickable(onClick = onThumbClick, onLongClick = onLongClick),
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        VideoThumb(videos.getOrNull(0), Modifier.weight(2f).fillMaxHeight())
        if (folder.videoCount > 1) Column(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          VideoThumb(videos.getOrNull(1), Modifier.weight(1f).fillMaxWidth())
          if (folder.videoCount > 2) VideoThumb(videos.getOrNull(2), Modifier.weight(1f).fillMaxWidth())
        }
      }
      if (isSelected) {
        Box(
          Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            Icons.Filled.Check,
            "Selected",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary).padding(6.dp),
          )
        }
      }
    }
    Column {
      Text(
        folder.name,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        (if (folder.videoCount == 1) "1 video" else "${folder.videoCount} videos") +
          (if (newVideoCount > 0) " · $newVideoCount new" else "") +
          (if (isRecentlyPlayed) " · last played" else ""),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}
