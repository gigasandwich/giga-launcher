package mg.giga.launcher.apps

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build

fun findCategoryTitle(context: Context, applicationInfo: ApplicationInfo?): String? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || applicationInfo == null) return null
    return ApplicationInfo.getCategoryTitle(context, applicationInfo.category)?.toString()
}
