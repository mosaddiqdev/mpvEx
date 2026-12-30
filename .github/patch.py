import re
B = "app/src/main/java/app/marlboroadvance/mpvex/ui/browser/"

def edit(name, old, new, regex=False):
    p = B + name
    s = open(p).read()
    s, n = re.subn(old if regex else re.escape(old), lambda m: new, s, count=1, flags=re.S)
    assert n == 1, (name, old)
    open(p, "w").write(s)

m = "MainScreen.kt"
edit(m, r'transitionSpec = \{.*?label = "tab_animation"',
     'transitionSpec = { fadeIn(tween(180, delayMillis = 60)) togetherWith fadeOut(tween(90)) },\n          label = "tab_animation"', True)

f = "folderlist/FolderListScreen.kt"
edit(f, "onSearchClick = { isSearching = !isSearching },",
     "onSearchClick = if (mediaLayoutMode == MediaLayoutMode.GRID) null else { { isSearching = !isSearching } },")
edit(f, "bottom = navigationBarHeight\n", "bottom = navigationBarHeight + 96.dp\n")

edit("components/BrowserTopBar.kt", r"containerColor = if \(MaterialTheme\.colorScheme\.background == Color\.Black\) \{.*?\} else \{.*?\},",
     "containerColor = MaterialTheme.colorScheme.background,", True)

h = "folderlist/HomePieces.kt"
edit(h, "@Composable\nprivate fun VideoThumb", "private val previewCache = java.util.concurrent.ConcurrentHashMap<String, List<Video>>()\n\n@Composable\nprivate fun VideoThumb")
edit(h, "produceState(emptyList<Video>(), folder.bucketId, folder.videoCount) {", "produceState(previewCache[folder.bucketId].orEmpty(), folder.bucketId, folder.videoCount) {")
edit(h, "}.getOrDefault(emptyList())\n  }\n\n  Column(\n    modifier = Modifier\n      .fillMaxWidth()\n      .combinedClickable", "}.getOrDefault(emptyList())\n    previewCache[folder.bucketId] = value\n  }\n\n  Column(\n    modifier = Modifier\n      .fillMaxWidth()\n      .combinedClickable")
edit(h, "        Column(\n          modifier = Modifier.weight(1f).fillMaxHeight(),", "        if (folder.videoCount > 1) Column(\n          modifier = Modifier.weight(1f).fillMaxHeight(),")
edit(h, "          VideoThumb(videos.getOrNull(2), Modifier.weight(1f).fillMaxWidth())", "          if (folder.videoCount > 2) VideoThumb(videos.getOrNull(2), Modifier.weight(1f).fillMaxWidth())")
edit(h, '"${folder.videoCount} videos" +', '(if (folder.videoCount == 1) "1 video" else "${folder.videoCount} videos") +')
