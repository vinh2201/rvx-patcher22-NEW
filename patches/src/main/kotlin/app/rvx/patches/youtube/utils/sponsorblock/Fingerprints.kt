package app.rvx.patches.youtube.utils.sponsorblock

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.extension.Constants.EXTENSION_PATH
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun ClassDef.getRectangleFieldInvalidatorMethodMatch() = firstMethodComposite {
    returnType("V")
    parameterTypes()
    custom {
        indexOfInvalidateInstruction(this) >= 0
    }
}

internal val BytecodePatchContext.segmentPlaybackControllerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("V")
    parameterTypes("Ljava/lang/Object;")
    opcodes(
        Opcode.CONST_STRING,
    )
    name("setSponsorBarRect")
    custom {
        definingClass == "$EXTENSION_PATH/sponsorblock/SegmentPlaybackController;"
    }
}

internal fun indexOfInvalidateInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        getReference<MethodReference>()?.name == "invalidate"
    }
