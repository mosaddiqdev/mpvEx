import re
B = "app/src/main/java/app/marlboroadvance/mpvex/"

def edit(name, pattern, new):
    p = B + name
    s = open(p).read()
    s, n = re.subn(pattern, lambda m: new, s, count=1, flags=re.S)
    assert n == 1, (name, pattern)
    open(p, "w").write(s)

a = "preferences/AppearancePreferences.kt"
edit(a, r"SeekbarStyle\.Thick\)", "SeekbarStyle.Standard)")
edit(a, r'"BACKGROUND_PLAYBACK,LOCK_CONTROLS,[A-Z_,]*"', '"LOCK_CONTROLS,SCREEN_ROTATION,PLAYBACK_SPEED"')
edit(a, r'"SCREEN_ROTATION,DECODER,[A-Z_,]*"', '"LOCK_CONTROLS,SCREEN_ROTATION,PLAYBACK_SPEED,AUDIO_TRACK,SUBTITLES,MORE_OPTIONS"')

m = "ui/player/controls/components/sheets/MoreSheet.kt"
edit(m, r"  modifier: Modifier = Modifier,\n\) \{", "  modifier: Modifier = Modifier,\n  extraContent: @Composable () -> Unit = {},\n) {")
edit(m, r"verticalArrangement = Arrangement\.spacedBy\(MaterialTheme\.spacing\.smaller\),\n    \) \{\n", "verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.smaller),\n    ) {\n      extraContent()\n")

p = "ui/player/controls/PlayerSheets.kt"
edit(p, r"        onAnime4KChanged = \{ \},\n", "        onAnime4KChanged = { },\n        extraContent = {\n          app.marlboroadvance.mpvex.ui.player.controls.HiddenButtons(viewModel, chapters, onShowSheet, onOpenPanel)\n        },\n")
