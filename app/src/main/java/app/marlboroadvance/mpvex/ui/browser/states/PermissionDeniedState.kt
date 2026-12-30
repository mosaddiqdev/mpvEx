@file:Suppress("DEPRECATION")

package app.marlboroadvance.mpvex.ui.browser.states

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.BuildConfig
import app.marlboroadvance.mpvex.R

@SuppressLint("UseKtx")
@Composable
fun PermissionDeniedState(
  onRequestPermission: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val uriHandler = LocalUriHandler.current
  var showExplanation by remember { mutableStateOf(false) }

  val scopedOnly = BuildConfig.SCOPED_STORAGE_ONLY
  val opensSettings = !scopedOnly && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

  val requestAccess: () -> Unit = {
    if (opensSettings) {
      try {
        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
        intent.data = Uri.parse("package:${context.packageName}")
        context.startActivity(intent)
      } catch (_: Exception) {
        context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
      }
    } else {
      onRequestPermission()
    }
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .padding(start = 24.dp, end = 24.dp, bottom = 96.dp),
  ) {
    val screenHeight = maxHeight
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .heightIn(min = screenHeight),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      if (screenHeight >= 620.dp) ThumbnailWall() else Spacer(Modifier.height(24.dp))

      Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Your videos,\nall in one place",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Allow file access so mpvEx can find your videos and subtitles.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        if (opensSettings) SwitchPreview()

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Button(
            onClick = requestAccess,
            shape = CircleShape,
            modifier = Modifier
              .fillMaxWidth()
              .height(56.dp),
          ) {
            Text(
              text = if (opensSettings) "Open settings" else "Allow access",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          TextButton(onClick = { showExplanation = true }) {
            Text("Why is this needed?", color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }
  }

  if (showExplanation) {
    AlertDialog(
      onDismissRequest = { showExplanation = false },
      title = { Text("Why this permission is needed") },
      text = {
        Text(
          if (scopedOnly) {
            "It is used to find and display your videos, play them and load subtitle files. mpvEx is open source, so you can check how it is used."
          } else {
            "Android 11 and later need All files access so mpvEx can find media and subtitle files, including ones the system does not recognise. It does not give access to other apps’ private data. mpvEx is open source, so you can check how it is used."
          },
        )
      },
      confirmButton = {
        TextButton(onClick = { showExplanation = false }) {
          Text(stringResource(R.string.got_it))
        }
      },
      dismissButton = {
        TextButton(onClick = { uriHandler.openUri("https://github.com/marlboro-advance/mpvex") }) {
          Text("View source")
        }
      },
    )
  }
}

/** Decorative preview of a video library. */
@Composable
private fun ThumbnailWall() {
  val tile = MaterialTheme.colorScheme.surfaceContainerHighest
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 24.dp, bottom = 24.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    repeat(3) { column ->
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val height = if (column == 1) 112.dp else 92.dp
        listOf(1f, 0.4f).forEach { opacity ->
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(height)
              .alpha(opacity)
              .clip(RoundedCornerShape(14.dp))
              .background(tile),
          )
        }
      }
    }
  }
}

/** Shows the switch the user has to turn on in Android settings. */
@Composable
private fun SwitchPreview() {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(MaterialTheme.colorScheme.surfaceContainer)
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = "On the next screen, turn this on",
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        painter = painterResource(R.drawable.ic_xplay_foreground),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(48.dp),
      )
      Text(
        text = "Allow access to manage all files",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 8.dp),
      )
      Switch(checked = true, onCheckedChange = null)
    }
  }
}
