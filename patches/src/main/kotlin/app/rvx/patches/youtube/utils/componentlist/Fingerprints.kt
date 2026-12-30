package app.rvx.patches.youtube.utils.componentlist

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.name
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.extension.Constants.UTILS_PATH
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun ClassDef.getComponentListMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("Ljava/util/List;")
    custom {
        val method = this
        method.indexOfFirstInstruction {
            opcode == Opcode.INVOKE_STATIC &&
                    getReference<MethodReference>()?.name == "nCopies"
        } >= 0
    }
}

internal val BytecodePatchContext.lazilyConvertedElementPatchMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.STATIC)
    name("hookElementList")
    custom {
        definingClass == "$UTILS_PATH/LazilyConvertedElementPatch;"
    }
}


