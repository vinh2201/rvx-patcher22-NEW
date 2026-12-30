package app.rvx.patches.music.misc.share

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.music.utils.resourceid.bottomSheetRecyclerView
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

internal val BytecodePatchContext.bottomSheetRecyclerViewMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PROTECTED, AccessFlags.FINAL)
    returnType("Lj${'$'}/util/Optional;")
    parameterTypes()
    instructions(literal(bottomSheetRecyclerView))
}
