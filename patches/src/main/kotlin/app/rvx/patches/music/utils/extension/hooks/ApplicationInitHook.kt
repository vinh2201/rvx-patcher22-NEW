package app.rvx.patches.music.utils.extension.hooks

import app.revanced.patcher.custom
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.revanced.patcher.patch.BytecodePatchContext
import app.rvx.patches.shared.extension.extensionHook
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val BytecodePatchContext.applicationInitMethodMatch by composingFirstMethodByStrings("activity") {
    returnType("V")
    parameterTypes()
    name("onCreate")
    custom {
        indexOfFirstInstruction {
            opcode == Opcode.INVOKE_VIRTUAL &&
                    getReference<MethodReference>()?.name == "getRunningAppProcesses"
        } >= 0
    }
}

internal val applicationInitHook = extensionHook(
    methodMatch = BytecodePatchContext::applicationInitMethodMatch,
)
