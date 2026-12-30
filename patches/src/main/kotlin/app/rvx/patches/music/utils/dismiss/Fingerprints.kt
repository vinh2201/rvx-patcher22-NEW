package app.rvx.patches.music.utils.dismiss

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.dismissQueueMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("L")
    name("handleDismissWatchEvent")
    custom {
        indexOfDismissQueueInstruction(this) >= 0
    }
}

internal fun indexOfDismissQueueInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.definingClass?.endsWith("/MppWatchWhileLayout;") == true
    }
