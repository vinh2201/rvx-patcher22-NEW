package app.rvx.patches.shared.viewgroup

import app.revanced.patcher.firstMethod
import app.revanced.patcher.firstClassDef
import app.revanced.patcher.extensions.addInstructions
import app.revanced.patcher.patch.bytecodePatch
import app.rvx.patches.shared.extension.Constants.EXTENSION_UTILS_CLASS_DESCRIPTOR

val viewGroupMarginLayoutParamsHookPatch = bytecodePatch(
    description = "viewGroupMarginLayoutParamsHookPatch"
) {
    apply {
        val setViewGroupMarginCall = with(
            viewGroupMarginParentMethodMatch.immutableClassDef
                .getViewGroupMarginMethodMatch().method
        ) {
            "$definingClass->$name(Landroid/view/View;II)V"
        }

        firstClassDef(EXTENSION_UTILS_CLASS_DESCRIPTOR).firstMethod {
            name == "hideViewGroupByMarginLayoutParams"
        }.addInstructions(
            0, """
                const/4 v0, 0x0
                invoke-static {p0, v0, v0}, $setViewGroupMarginCall
                """
        )
    }
}

