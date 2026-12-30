package app.rvx.patches.youtube.utils.bottomsheet

import app.revanced.patcher.firstMethod
import app.revanced.patcher.firstClassDef
import app.revanced.patcher.extensions.addInstruction
import app.revanced.patcher.patch.bytecodePatch
import app.rvx.patches.youtube.utils.extension.Constants.UTILS_PATH

private const val EXTENSION_BOTTOM_SHEET_HOOK_CLASS_DESCRIPTOR =
    "$UTILS_PATH/BottomSheetHookPatch;"

val bottomSheetHookPatch = bytecodePatch(
    description = "bottomSheetHookPatch"
) {
    apply {
        val bottomSheetClass =
            bottomSheetBehaviorMethodMatch.immutableMethod.definingClass

        arrayOf(
            "onAttachedToWindow",
            "onDetachedFromWindow"
        ).forEach { methodName ->
            firstClassDef(bottomSheetClass).firstMethod {
                name == methodName
            }.addInstruction(
                1,
                "invoke-static {}, $EXTENSION_BOTTOM_SHEET_HOOK_CLASS_DESCRIPTOR->$methodName()V"
            )
        }
    }
}
