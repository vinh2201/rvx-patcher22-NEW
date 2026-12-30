package app.rvx.patches.shared.dialog

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.ageVerifiedMethodMatch by composingFirstMethodByStrings(
    "com.google.android.libraries.youtube.rendering.elements.sender_view",
    "com.google.android.libraries.youtube.innertube.endpoint.tag",
    "com.google.android.libraries.youtube.innertube.bundle",
    "com.google.android.libraries.youtube.logging.interaction_logger",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "Ljava/util/Map;")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.INVOKE_VIRTUAL,
        Opcode.RETURN_VOID,
    )
}

internal val BytecodePatchContext.createDialogMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PROTECTED)
    returnType("V")
    parameterTypes("L", "L", "Ljava/lang/String;")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IPUT_OBJECT,
        Opcode.IGET_OBJECT,
        // dialog.show()
        Opcode.INVOKE_VIRTUAL,
    )
}

