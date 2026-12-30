package app.rvx.patches.shared.tracking

import app.revanced.patcher.after
import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.instruction
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Copy URL from sharing panel
 */
internal val BytecodePatchContext.copyTextEndpointMethodMatch by composingFirstMethodByStrings("text/plain") {
    returnType("V")
    parameterTypes("L", "Ljava/util/Map;")
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.CONST_STRING,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.IGET_OBJECT,
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_INTERFACE,
        Opcode.RETURN_VOID,
    )
}

/**
 * Sharing panel
 */
internal val BytecodePatchContext.shareLinkFormatterMethodMatch by composingFirstMethod {
    instructions(
        Opcode.IGET_OBJECT(),
        after(Opcode.CHECK_CAST()),
        after(Opcode.GOTO()),
        after(instruction()),
        after(Opcode.INVOKE_VIRTUAL()),
    )
    custom {
        val method = this
        method.implementation
            ?.instructions
            ?.withIndex()
            ?.filter { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference
                instruction.opcode == Opcode.SGET_OBJECT &&
                        reference is FieldReference &&
                        reference.name == "androidAppEndpoint"
            }
            ?.map { (index, _) -> index }
            ?.size == 2
    }
}

/**
 * Sharing panel of System
 */
internal val BytecodePatchContext.systemShareLinkFormatterMethodMatch by composingFirstMethodByStrings("YTShare_Logging_Share_Intent_Endpoint_Byte_Array") {
    returnType("V")
    parameterTypes("L", "Ljava/util/Map;")
}
