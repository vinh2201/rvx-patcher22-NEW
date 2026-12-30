package app.rvx.patches.youtube.utils.lottie

import app.revanced.patcher.firstMethod
import app.revanced.patcher.firstClassDef
import app.revanced.patcher.extensions.addInstruction
import app.revanced.patcher.patch.bytecodePatch
import app.rvx.patches.youtube.utils.extension.Constants.UTILS_PATH

private const val EXTENSION_CLASS_DESCRIPTOR =
    "$UTILS_PATH/LottieAnimationViewPatch;"

val lottieAnimationViewHookPatch = bytecodePatch(
    description = "lottieAnimationViewHookPatch",
) {
    apply {

        firstClassDef(EXTENSION_CLASS_DESCRIPTOR).firstMethod {
            name == "setAnimation"
        }.addInstruction(
            0,
            "invoke-virtual {p0, p1}, " +
                    LOTTIE_ANIMATION_VIEW_CLASS_DESCRIPTOR +
                    "->" +
                    setAnimationMethodMatch.method.name +
                    "(I)V"
        )

    }
}
