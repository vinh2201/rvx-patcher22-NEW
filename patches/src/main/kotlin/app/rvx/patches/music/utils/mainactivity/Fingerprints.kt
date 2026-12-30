package app.rvx.patches.music.utils.mainactivity

import app.revanced.patcher.custom
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings


internal val BytecodePatchContext.mainActivityMethodMatch by composingFirstMethodByStrings(
    "android.intent.action.MAIN",
    "FEmusic_home",
) {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    name("onCreate")
    custom {
        immutableClassDef.endsWith("Activity;")
    }
}
