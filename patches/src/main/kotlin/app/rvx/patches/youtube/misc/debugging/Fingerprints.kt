package app.rvx.patches.youtube.misc.debugging

import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef

internal fun ClassDef.getCurrentWatchNextResponseMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes("L")
}

internal val BytecodePatchContext.currentWatchNextResponseParentMethodMatch by composingFirstMethodByStrings("currentWatchNextResponse") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    parameterTypes()
}
