package app.rvx.patches.youtube.general.livering

import app.revanced.patcher.custom
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.clientSettingEndpointMethodMatch by composingFirstMethodByStrings(
    "force_fullscreen",
    "PLAYBACK_START_DESCRIPTOR_MUTATOR",
    "VideoPresenterConstants.VIDEO_THUMBNAIL_BITMAP_KEY",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "Ljava/util/Map;")
    custom {
        indexOfPlaybackStartDescriptorInstruction(this) >= 0
    }
}

internal fun indexOfPlaybackStartDescriptorInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_VIRTUAL &&
                reference?.returnType == "Lcom/google/android/libraries/youtube/player/model/PlaybackStartDescriptor;" &&
                reference.parameterTypes.isEmpty()
    }
