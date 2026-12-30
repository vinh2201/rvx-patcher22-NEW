package app.rvx.patches.shared.spoof.guide

import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef

internal val BytecodePatchContext.guideEndpointConstructorMethodMatch by composingFirstMethodByStrings("guide") {
    returnType("V")
    name("<init>")
}

internal fun ClassDef.getGuideEndpointRequestBodyMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PROTECTED, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.RETURN_VOID,
    )
}

