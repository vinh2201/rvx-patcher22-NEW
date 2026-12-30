package app.rvx.patches.youtube.utils.fix.shortsplayback

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType


internal const val SHORTS_PLAYBACK_PRIMARY_FEATURE_FLAG = 45387052L

internal val BytecodePatchContext.shortsPlaybackPrimaryMethodMatch by composingFirstMethod {
    returnType("Z")
    instructions(literal(SHORTS_PLAYBACK_PRIMARY_FEATURE_FLAG))
}

internal const val SHORTS_PLAYBACK_SECONDARY_FEATURE_FLAG = 45378771L

internal val BytecodePatchContext.shortsPlaybackSecondaryMethodMatch by composingFirstMethod {
    returnType("L")
    instructions(literal(SHORTS_PLAYBACK_SECONDARY_FEATURE_FLAG))
}