package app.rvx.patches.music.video.information

import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.playerControllerSetTimeReferenceMethodMatch by composingFirstMethodByStrings("Media progress reported outside media playback: ") {
    returnType("V")
    opcodes(
        Opcode.INVOKE_DIRECT_RANGE,
        Opcode.IGET_OBJECT,
    )
}

internal val BytecodePatchContext.videoEndMethodMatch by composingFirstMethodByStrings("Attempting to seek during an ad")

internal val BytecodePatchContext.videoIdMethodMatch by composingFirstMethodByStrings("Null initialPlayabilityStatus") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "Ljava/lang/String;")
}
