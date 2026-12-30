package app.rvx.patches.reddit.layout.toolbar

import app.revanced.patcher.definingClass
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

internal val BytecodePatchContext.homePagerScreenMethodMatch by composingFirstMethodByStrings("recapNavEntryPointDelegate") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    parameterTypes("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;")
    definingClass("/HomePagerScreen;")
}

