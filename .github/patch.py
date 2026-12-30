import re
B = "app/src/main/java/app/marlboroadvance/mpvex/"

def sub(path, old, new, count=1):
    s = open(path).read()
    assert s.count(old) >= count, (path, old)
    open(path, "w").write(s.replace(old, new, count))

f = B + "ui/browser/folderlist/FolderListScreen.kt"
s = open(f).read()
head, grid = s.split("private fun GridContent(")
grid, rest = grid.split("private fun ListContent(")
grid = grid.replace("  onFolderLongClick: (VideoFolder) -> Unit,\n", "  onFolderLongClick: (VideoFolder) -> Unit,\n  onSearch: () -> Unit,\n", 1)
item = "      item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {\n        HomeHeader(folders = folders, onSearch = onSearch)\n      }\n"
assert "      items(folders.size) { index ->" in grid
grid = grid.replace("      items(folders.size) { index ->", item + "      items(folders.size) { index ->", 1)
assert "        FolderCard(" in grid
grid = grid.replace("        FolderCard(", "        FolderTile(", 1)

head, content = head.split("private fun FolderListContent(")
content = content.replace("  onFolderLongClick: (VideoFolder) -> Unit,\n", "  onFolderLongClick: (VideoFolder) -> Unit,\n  onSearch: () -> Unit,\n", 1)
assert "GridContent(" in content
content = re.sub(r"( +)GridContent\(\n", lambda m: m.group(0) + m.group(1) + "  onSearch = onSearch,\n", content, count=1)
assert "              FolderListContent(\n" in head
head = head.replace("              FolderListContent(\n", "              FolderListContent(\n                onSearch = { isSearching = true },\n", 1)
open(f, "w").write(head + "private fun FolderListContent(" + content + "private fun GridContent(" + grid + "private fun ListContent(" + rest)

p = B + "preferences/BrowserPreferences.kt"
sub(p, "MediaLayoutMode. LIST)", "MediaLayoutMode.GRID)")
sub(p, "if (isTablet) 4 else 3)", "if (isTablet) 4 else 2)")
