package app.rvx.patches.shared.textcomponent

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

internal val BytecodePatchContext.textComponentConstructorMethodMatch by composingFirstMethodByStrings("TextComponent") {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.CONSTRUCTOR)
    returnType("V")
}

internal fun ClassDef.getTextComponentContextMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PROTECTED, AccessFlags.FINAL)
    returnType("L")
    parameterTypes("L")
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.IGET_OBJECT,
        Opcode.IGET_OBJECT,
        Opcode.IGET_BOOLEAN,
    )
}
