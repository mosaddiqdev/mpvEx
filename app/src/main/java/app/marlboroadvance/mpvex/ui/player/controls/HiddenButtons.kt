package app.marlboroadvance.mpvex.ui.player.controls

import android.content.res.Configuration.ORIENTATION_PORTRAIT
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.preferences.AppearancePreferences
import app.marlboroadvance.mpvex.preferences.PlayerButton
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.ui.player.Decoder.Companion.getDecoderFromValue
import app.marlboroadvance.mpvex.ui.player.Panels
import app.marlboroadvance.mpvex.ui.player.PlayerActivity
import app.marlboroadvance.mpvex.ui.player.PlayerViewModel
import app.marlboroadvance.mpvex.ui.player.Sheets
import dev.vivvvek.seeker.Segment
import `is`.xyz.mpv.MPVLib
import org.koin.compose.koinInject

private val notInMenu = setOf("BACK_ARROW", "VIDEO_TITLE", "CURRENT_CHAPTER", "MORE_OPTIONS", "NONE")

/** Every player button that is not on screen in the current layout, shown in the More menu. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HiddenButtons(
  viewModel: PlayerViewModel,
  chapters: List<Segment>,
  onOpenSheet: (Sheets) -> Unit,
  onOpenPanel: (Panels) -> Unit,
) {
  val preferences = koinInject<AppearancePreferences>()
  val topLeft by preferences.topLeftControls.collectAsState()
  val topRight by preferences.topRightControls.collectAsState()
  val bottomLeft by preferences.bottomLeftControls.collectAsState()
  val bottomRight by preferences.bottomRightControls.collectAsState()
  val portraitBottom by preferences.portraitBottomControls.collectAsState()
  val isPortrait = LocalConfiguration.current.orientation == ORIENTATION_PORTRAIT

  val visible = (if (isPortrait) portraitBottom else "$topLeft,$topRight,$bottomLeft,$bottomRight")
    .split(',')
    .map { it.trim() }
    .toSet()

  val speed by MPVLib.propFloat["speed"].collectAsState()
  val chapter by MPVLib.propInt["chapter"].collectAsState()
  val hwdec by MPVLib.propString["hwdec-current"].collectAsState()
  val zoom by viewModel.videoZoom.collectAsState()
  val aspect by viewModel.videoAspect.collectAsState()
  val activity = LocalActivity.current as PlayerActivity

  FlowRow(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    PlayerButton.entries
      .filter { it.name !in visible && it.name !in notInMenu }
      .forEach { button ->
        RenderPlayerButton(
          button = button,
          chapters = chapters,
          currentChapter = chapter,
          isPortrait = isPortrait,
          isSpeedNonOne = kotlin.math.abs((speed ?: 1f) - 1f) > 0.001f,
          currentZoom = zoom,
          aspect = aspect,
          mediaTitle = null,
          hideBackground = true,
          decoder = getDecoderFromValue(hwdec ?: "auto"),
          playbackSpeed = speed ?: 1f,
          onBackPress = {},
          onOpenSheet = onOpenSheet,
          onOpenPanel = onOpenPanel,
          viewModel = viewModel,
          activity = activity,
          buttonSize = 48.dp,
        )
      }
  }
}
