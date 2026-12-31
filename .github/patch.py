import glob, re
C = "app/src/main/java/app/marlboroadvance/mpvex/ui/player/controls/"
BG = r"MaterialTheme\.colorScheme\.surfaceContainer\.copy\(\s*alpha = 0\.55f,?\s*\)"
EDGE = r"MaterialTheme\.colorScheme\.outlineVariant\.copy\(\s*alpha = 0\.4f,?\s*\)"
CLEAR = "androidx.compose.ui.graphics.Color.Transparent"
# Messages and sliders float over bare video, so they keep a plain dark backing.
FLOATING = ("PlayerUpdates.kt", "VerticalSliders.kt", "SpeedControlSlider.kt")

# 1. Play/pause becomes the one solid button.
p = C + "PlayerControls.kt"
parts = open(p).read().split("viewModel.pauseUnpause()")
assert len(parts) == 3
for i in (1, 2):
    end = parts[i].index("Image(")
    seg = parts[i][:end]
    seg, a = re.subn(r"color =\s*if \(!hideBackground\) \{.*?\} else \{.*?\},", "color = MaterialTheme.colorScheme.primary,", seg, count=1, flags=re.S)
    seg, b = re.subn(r"contentColor = [^\n]*,", "contentColor = MaterialTheme.colorScheme.onPrimary,", seg, count=1)
    seg, c = re.subn(r"border =\s*if \(!hideBackground\) \{.*?\} else \{\s*null\s*\},", "border = null,", seg, count=1, flags=re.S)
    assert a == b == c == 1, (i, a, b, c)
    parts[i] = seg + parts[i][end:]
s = "viewModel.pauseUnpause()".join(parts)

# 2. An even, light dim behind the controls so bare icons stay readable.
for stop in (".4f", ".6f"):
    old = "Pair(%s, Color.Transparent)," % stop
    assert old in s
    s = s.replace(old, "Pair(%s, Color.Black.copy(alpha = 0.4f))," % stop, 1)
open(p, "w").write(s)

# 3. Every other button loses its grey disc and outline.
for p in glob.glob(C + "*.kt") + glob.glob(C + "components/*.kt"):
    s = open(p).read()
    fill = "androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.65f)" if p.endswith(FLOATING) else CLEAR
    s = re.sub(BG, fill, s)
    s = re.sub(EDGE, CLEAR, s)
    open(p, "w").write(s)
