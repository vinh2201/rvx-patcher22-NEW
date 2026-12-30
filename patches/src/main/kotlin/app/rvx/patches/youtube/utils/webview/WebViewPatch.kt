package app.rvx.patches.youtube.utils.webview

import app.revanced.patcher.patch.BytecodePatchContext
import app.rvx.patches.shared.webview.webViewPatch
import app.rvx.patches.youtube.utils.extension.sharedExtensionPatch

val webViewPatch = webViewPatch(
    block = {
        dependsOn(sharedExtensionPatch)
    },
    targetActivityOnCreateMethodMatch = BytecodePatchContext::vrWelcomeActivityOnCreateMethodMatch,
)
