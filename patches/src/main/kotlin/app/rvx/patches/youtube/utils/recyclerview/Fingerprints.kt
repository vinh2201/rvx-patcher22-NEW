package app.rvx.patches.youtube.utils.recyclerview

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

internal const val RECYCLER_VIEW_BUILDER_FEATURE_FLAG = 45382015L

internal val BytecodePatchContext.recyclerViewBuilderMethodMatch by composingFirstMethod {
    instructions(literal(RECYCLER_VIEW_BUILDER_FEATURE_FLAG))
}

internal val BytecodePatchContext.recyclerViewTreeObserverMethodMatch by composingFirstMethodByStrings("LithoRVSLCBinder") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    custom {
        val parameterTypes = parameterTypes
        parameterTypes.size > 2 &&
                parameterTypes[1] == "Landroid/support/v7/widget/RecyclerView;"
    }
}
