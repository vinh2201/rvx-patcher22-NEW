package app.rvx.patches.youtube.utils.fix.bottomui

import app.rvx.util.injectLiteralInstructionBooleanCall
import app.revanced.patcher.patch.bytecodePatch

val cfBottomUIPatch = bytecodePatch(
    description = "cfBottomUIPatch"
) {

    apply {
        /**
         * This issue only affects some versions of YouTube.
         * Therefore, this patch only applies to versions that can resolve this fingerprint.
         */
        mapOf(
            fullscreenButtonPositionMethodMatch to FULLSCREEN_BUTTON_POSITION_FEATURE_FLAG,
            fullscreenButtonViewStubMethodMatch to FULLSCREEN_BUTTON_VIEW_STUB_FEATURE_FLAG,
            playerBottomControlsExploderFeatureFlagMethodMatch to PLAYER_BOTTOM_CONTROLS_EXPLODER_FEATURE_FLAG,
        ).forEach { (match, literalValue) ->
            if (match.immutableMethodOrNull != null) {
                match.method.injectLiteralInstructionBooleanCall(
                    literalValue,
                    "0x0"
                )
            }
        }


    }
}
