package mg.giga.launcher.home

import mg.giga.launcher.items.Item
import mg.giga.launcher.navigation.CodePurpose
import mg.giga.launcher.navigation.LauncherScreen

fun findEditingScreen(item: Item): LauncherScreen =
    if (item.needsCode) LauncherScreen.EnterCode(CodePurpose.EditItem(item.id)) else LauncherScreen.EditItem(item.id)
