package mg.giga.launcher.apps

import android.content.ComponentName

fun ComponentName.toAppId() = AppId(flattenToString())

fun AppId.toComponentName(): ComponentName? = ComponentName.unflattenFromString(value)
