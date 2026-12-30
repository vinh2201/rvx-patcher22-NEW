package app.rvx.patches.youtube.utils.request

import app.revanced.patcher.custom
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.buildInitPlaybackRequestMethodMatch by composingFirstMethodByStrings(
    "Content-Type",
    "Range",
) {
    returnType("Lorg/chromium/net/UrlRequest\$Builder;")
    parameterTypes("L")
    opcodes(
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IGET_OBJECT, // Moves the request URI string to a register to build the request with.
    )
    custom {
        indexOfUriToStringInstruction(this) >= 0 &&
                indexOfMapInstruction(this) >= 0 &&
                !AccessFlags.STATIC.isSet(accessFlags)
    }
}

internal fun indexOfMapInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.IGET_OBJECT &&
                getReference<FieldReference>()?.type == "Ljava/util/Map;"
    }

internal fun indexOfUriToStringInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>().toString() == "Landroid/net/Uri;->toString()Ljava/lang/String;"
    }
