package app.rvx.patches.shared.customspeed

import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef

internal val BytecodePatchContext.arrayGeneratorMethodMatch by composingFirstMethodByStrings("0.0#") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("[L", String::startsWith)
    opcodes(
        Opcode.CONST_4,
        Opcode.NEW_ARRAY,
    )
}

internal val BytecodePatchContext.limiterFallBackMethodMatch by composingFirstMethodByStrings("Playback rate: %f") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    parameterTypes("L")
    opcodes(
        Opcode.CONST_HIGH16,
        Opcode.CONST_HIGH16,
        Opcode.INVOKE_STATIC,
    )
}

internal fun ClassDef.getLimiterMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("F")
    opcodes(
        Opcode.CONST_HIGH16,
        Opcode.CONST_HIGH16,
        Opcode.INVOKE_STATIC,
    )
}
