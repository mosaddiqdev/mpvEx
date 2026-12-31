package app.marlboroadvance.mpvex.ui.player.controls

/** A swipe across this share of the screen height covers 0 to 100%. */
private const val FULL_RANGE_HEIGHT = 0.7f

/**
 * Tracks one volume or brightness swipe. It adds up finger movement and clamps as it goes,
 * so reversing direction at either end responds immediately.
 */
class LevelSwipe(
  val isBrightness: Boolean,
  private var level: Float,
  private var lastY: Float,
) {
  var lastVolume = -1
  var lastMpvVolume = -1

  fun moveTo(y: Float, screenHeight: Int, max: Float): Float {
    level = (level + (lastY - y) / (screenHeight * FULL_RANGE_HEIGHT)).coerceIn(0f, max)
    lastY = y
    return level
  }
}
