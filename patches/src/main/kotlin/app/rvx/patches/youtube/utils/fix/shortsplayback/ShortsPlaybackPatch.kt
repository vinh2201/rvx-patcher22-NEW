package app.rvx.patches.youtube.utils.fix.shortsplayback

import app.rvx.util.injectLiteralInstructionBooleanCall
import app.revanced.patcher.patch.bytecodePatch

val shortsPlaybackPatch = bytecodePatch(
    description = "shortsPlaybackPatch"
) {

    apply {
        /**
         * This issue only affects some versions of YouTube.
         * Therefore, this patch only applies to versions that can resolve this fingerprint.
         *
         * RVX applies default video quality to Shorts as well, so this patch is required.
         */
        mapOf(
            shortsPlaybackPrimaryMethodMatch to SHORTS_PLAYBACK_PRIMARY_FEATURE_FLAG,
            shortsPlaybackSecondaryMethodMatch to SHORTS_PLAYBACK_SECONDARY_FEATURE_FLAG
        ).forEach { (match, literal) ->
            match.method.injectLiteralInstructionBooleanCall(
                literal,
                "0x0"
            )
        }
    }
}
