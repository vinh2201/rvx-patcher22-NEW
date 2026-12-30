package app.rvx.patches.reddit.misc.openlink

import app.revanced.patcher.custom
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.opcodes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal val BytecodePatchContext.customReportsMethodMatch by composingFirstMethodByStrings(
    "https://www.crisistextline.org/",
    "screenNavigator",
) {
    returnType("V")
    custom {
        indexOfScreenNavigatorInstruction(this) >= 0
    }
}

fun indexOfScreenNavigatorInstruction(method: Method) =
    method.indexOfFirstInstruction {
        (this as? ReferenceInstruction)?.reference?.toString()
            ?.contains("Landroid/app/Activity;Landroid/net/Uri;") == true
    }

internal val BytecodePatchContext.screenNavigatorMethodMatch by composingFirstMethodByStrings(
    "activity",
    "uri",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    opcodes(
        Opcode.CONST_STRING,
        Opcode.INVOKE_STATIC,
        Opcode.CONST_STRING,
        Opcode.INVOKE_STATIC,
    )
    custom {
        immutableClassDef.sourceFile == "RedditScreenNavigator.kt"
    }
}
