package app.rvx.patches.shared.spoof.browse

import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.browseEndpointConstructorMethodMatch by composingFirstMethodByStrings("browse") {
    returnType("V")
    name("<init>")
    custom {
        val method = this
        method.indexOfFirstInstructionReversed {
                    opcode == Opcode.INVOKE_STATIC &&
                            getReference<MethodReference>()?.toString() == "Ljava/util/Locale;->getDefault()Ljava/util/Locale;"
                } >= 0
    }
}

internal fun ClassDef.getBrowseEndpointRequestBodyMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PROTECTED, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.IGET_OBJECT,
    )
}

