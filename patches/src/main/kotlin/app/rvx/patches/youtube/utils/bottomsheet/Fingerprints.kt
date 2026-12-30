package app.rvx.patches.youtube.utils.bottomsheet

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.designBottomSheet

internal val BytecodePatchContext.bottomSheetBehaviorMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(designBottomSheet))
}
