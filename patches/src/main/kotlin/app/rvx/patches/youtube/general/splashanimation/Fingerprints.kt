package app.rvx.patches.youtube.general.splashanimation

import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.name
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

internal val BytecodePatchContext.splashAnimationMethodMatch by composingFirstMethodByStrings("PostCreateCalledKey") {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    definingClass("Activity;")
    name("onCreate")
    custom {
        indexOfStartAnimatedVectorDrawableInstruction(this) >= 0
    }
}

fun indexOfStartAnimatedVectorDrawableInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.toString() == "Landroid/graphics/drawable/AnimatedVectorDrawable;->start()V"
    }

internal fun ClassDef.getStartUpResourceIdMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Z")
    parameterTypes("I")
    instructions(3L())
    instructions(4L())
}

internal val BytecodePatchContext.startUpResourceIdParentMethodMatch by composingFirstMethodByStrings(
    "early type",
    "final type",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.DECLARED_SYNCHRONIZED)
    returnType("Z")
    parameterTypes("I", "I")
}
