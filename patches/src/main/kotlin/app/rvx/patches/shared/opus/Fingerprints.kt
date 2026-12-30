package app.rvx.patches.shared.opus

import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.codecReferenceMethodMatch by composingFirstMethodByStrings("itag") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("J")
    parameterTypes("L")
    opcodes(
        Opcode.INVOKE_SUPER,
    )
}

internal val BytecodePatchContext.codecSelectorMethodMatch by composingFirstMethodByStrings("Audio track id %s not in audio streams") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("L")
    opcodes(
        Opcode.NEW_INSTANCE,
        Opcode.NEW_INSTANCE,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT_OBJECT,
    )
}

