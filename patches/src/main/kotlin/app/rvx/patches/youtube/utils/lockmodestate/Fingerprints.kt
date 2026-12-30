package app.rvx.patches.youtube.utils.lockmodestate

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.lockModeStateMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC)
    returnType("L")
    parameterTypes()
    opcodes(
        Opcode.RETURN_OBJECT,
    )
    name("getLockModeStateEnum")
}
