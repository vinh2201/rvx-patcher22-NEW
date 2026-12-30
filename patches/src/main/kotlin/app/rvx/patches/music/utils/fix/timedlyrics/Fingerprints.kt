package app.rvx.patches.music.utils.fix.timedlyrics

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType


internal const val TIMED_LYRICS_PRIMARY_FEATURE_FLAG = 45685201L
internal const val TIMED_LYRICS_SECONDARY_FEATURE_FLAG = 45688384L

internal val BytecodePatchContext.timedLyricsPrimaryMethodMatch by composingFirstMethod {
    returnType("Z")
    instructions(literal(TIMED_LYRICS_PRIMARY_FEATURE_FLAG))
}

internal val BytecodePatchContext.timedLyricsSecondaryMethodMatch by composingFirstMethod {
    returnType("Z")
    instructions(literal(TIMED_LYRICS_SECONDARY_FEATURE_FLAG))
}
