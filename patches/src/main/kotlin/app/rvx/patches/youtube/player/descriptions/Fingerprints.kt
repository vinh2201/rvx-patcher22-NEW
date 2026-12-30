package app.rvx.patches.youtube.player.descriptions

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.opcodes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * This fingerprint is compatible with YouTube v18.35.xx~
 * Nonetheless, the patch works in YouTube v19.05.xx~
 */
internal val BytecodePatchContext.textViewComponentMethodMatch by composingFirstMethod {
    returnType("V")
    opcodes(
        Opcode.CMPL_FLOAT,
    )
    custom {
        implementation != null &&
                indexOfTextIsSelectableInstruction(this) >= 0
    }
}

internal fun indexOfTextIsSelectableInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_VIRTUAL &&
                reference?.name == "setTextIsSelectable" &&
                reference.definingClass != "Landroid/widget/TextView;"
    }