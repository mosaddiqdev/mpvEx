import subprocess
B = "app/src/main/java/app/marlboroadvance/mpvex/"

# 1. Put the redesigned screens back to the original. Theme default and icon stay.
subprocess.run(["git", "checkout", "f4ea63e", "--"] + [B + p for p in (
    "ui/browser/MainScreen.kt", "ui/browser/folderlist/FolderListScreen.kt",
    "preferences/BrowserPreferences.kt", "ui/browser/components/BrowserTopBar.kt",
    "ui/browser/states/PermissionDeniedState.kt")], check=True)
subprocess.run(["git", "rm", "-q", B + "ui/browser/FloatingNavBar.kt",
    B + "ui/browser/folderlist/HomePieces.kt"], check=True)

# 2. Use the new volume and brightness swipe.
p = B + "ui/player/controls/GestureHandler.kt"
s = open(p).read()

head, sep, s = s.partition("          val brightnessGestureSens")
assert sep

def once(old, new):
    global s
    assert old in s, old
    s = s.replace(old, new, 1)

once("          var gestureType: String? = null\n",
     "          var gestureType: String? = null\n          var swipe: LevelSwipe? = null\n")
once('                      "vertical" -> {\n                        if ((brightnessGesture || volumeGesture) && !isLongPressing) {\n                          isVerticalGestureActive = true\n',
     '                      "vertical" -> {\n                        if ((brightnessGesture || volumeGesture) && !isLongPressing) {\n                          isVerticalGestureActive = true\n                          swipe = null\n')

start = s.index("                        val amount = currentPosition.y - startPosition.y\n")
end = s.index("                        change.consume()\n", start)
new = '''                        val active = swipe ?: run {
                          // The side is chosen once, where the finger went down.
                          val onLeft = startPosition.x < size.width / 2
                          val isBrightness = when {
                            volumeGesture && brightnessGesture -> onLeft != swapVolumeAndBrightness
                            else -> brightnessGesture
                          }
                          val mpvVolume = currentMPVVolume ?: 100
                          val level = when {
                            isBrightness -> currentBrightness
                            currentVolume == viewModel.maxVolume && mpvVolume > 100 -> 1f + (mpvVolume - 100) / 100f
                            else -> currentVolume.toFloat() / viewModel.maxVolume
                          }
                          LevelSwipe(isBrightness, level, currentPosition.y).also { swipe = it }
                        }

                        if (active.isBrightness) {
                          val level = active.moveTo(currentPosition.y, size.height, 1f)
                          viewModel.changeBrightnessTo(level)
                          viewModel.displayBrightnessSlider()
                        } else {
                          val boost = volumeBoostingCap.coerceAtLeast(0) / 100f
                          val level = active.moveTo(currentPosition.y, size.height, 1f + boost)
                          val volume = (level.coerceAtMost(1f) * viewModel.maxVolume).roundToInt()
                          val mpvVolume = 100 + ((level - 1f).coerceAtLeast(0f) * 100).roundToInt()
                          if (volume != active.lastVolume) {
                            viewModel.changeVolumeTo(volume)
                            active.lastVolume = volume
                          }
                          if (volumeBoostingCap > 0 && mpvVolume != active.lastMpvVolume) {
                            viewModel.changeMPVVolumeTo(mpvVolume)
                            active.lastMpvVolume = mpvVolume
                          }
                          viewModel.displayVolumeSlider()
                        }

'''
s = s[:start] + new + s[end:]
if "import kotlin.math.roundToInt\n" not in head:
    assert "import kotlin.math.abs\n" in head
    head = head.replace("import kotlin.math.abs\n", "import kotlin.math.abs\nimport kotlin.math.roundToInt\n")
open(p, "w").write(head + sep + s)
