package app.rvx.patches.youtube.video.playbackstart

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

const val PLAYBACK_START_DESCRIPTOR_CLASS_DESCRIPTOR =
    "Lcom/google/android/libraries/youtube/player/model/PlaybackStartDescriptor;"

/**
 * Purpose of this method is not clear, and it's only used to identify
 * the obfuscated name of the videoId() method in PlaybackStartDescriptor.
 */
internal val BytecodePatchContext.playbackStartFeatureFlagMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes(PLAYBACK_START_DESCRIPTOR_CLASS_DESCRIPTOR)
    instructions(45380134L())
}

internal val BytecodePatchContext.shortsPlaybackStartIntentMethodMatch by composingFirstMethodByStrings(
    // None of these strings are unique.
    "com.google.android.apps.youtube.app.endpoint.flags",
    "ReelWatchFragmentArgs",
    "reels_fragment_descriptor",
) {
    exactAccessFlags(AccessFlags.PROTECTED, AccessFlags.FINAL)
    returnType("V")
    parameterTypes(
        "Lcom/google/android/libraries/youtube/player/model/PlaybackStartDescriptor;",
        "Ljava/util/Map;",
        "J",
        "Ljava/lang/String;",
    )
}

// Pre 19.25
internal val BytecodePatchContext.shortsPlaybackStartIntentLegacyMethodMatch by composingFirstMethodByStrings(
    // None of these strings are unique.
    "com.google.android.apps.youtube.app.endpoint.flags",
    "ReelWatchFragmentArgs",
    "reels_fragment_descriptor",
) {
    returnType("V")
    parameterTypes("L", "Ljava/util/Map;", "J", "Ljava/lang/String;", "Z", "Ljava/util/Map;")
}


