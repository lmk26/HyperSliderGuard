package io.github.lmk26.hypersliderguard

internal fun isSystemUiPluginDexPath(dexPath: String): Boolean =
    dexPath.contains("miui.systemui.plugin") ||
        dexPath.split(':').any { it.substringAfterLast('/') == "MIUISystemUIPlugin.apk" }
