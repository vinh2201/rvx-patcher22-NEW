package app.rvx.patches.music.utils.videotype

import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun ClassDef.getVideoTypeMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("L")
    parameterTypes("L")
    custom {
        indexOfGetEnumInstruction(this) >= 0
    }
}

internal fun indexOfGetEnumInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_STATIC &&
                reference?.name == "a" &&
                reference.parameterTypes.firstOrNull() == "I" &&
                reference.definingClass == reference.returnType
    }

internal val BytecodePatchContext.videoTypeParentMethodMatch by composingFirstMethodByStrings("RQ") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Z")
    parameterTypes("L", "L")
}
