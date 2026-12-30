package app.rvx.patches.youtube.utils.mainactivity

import app.revanced.patcher.definingClass
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings


/**
 * 'WatchWhileActivity' has been renamed to 'MainActivity' in YouTube v18.48.xx+
 * This fingerprint was added to prepare for YouTube v18.48.xx+
 */
internal val BytecodePatchContext.mainActivityMethodMatch by composingFirstMethodByStrings("PostCreateCalledKey") {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    definingClass("Activity;")
    name("onCreate")
}
