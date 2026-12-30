package app.rvx.patches.youtube.utils.pip

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.pipPlaybackMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes(PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR)
    opcodes(
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT,
        Opcode.IF_NEZ,
    )
}
