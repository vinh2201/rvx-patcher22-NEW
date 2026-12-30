package app.rvx.patches.youtube.utils.fullscreen

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.containsLiteralInstruction
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val NEXT_GEN_WATCH_LAYOUT_CLASS_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/app/watch/nextgenwatch/ui/NextGenWatchLayout;"

internal val BytecodePatchContext.nextGenWatchLayoutConstructorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    parameterTypes("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I")
    opcodes(
        Opcode.CHECK_CAST,
    )
    definingClass(NEXT_GEN_WATCH_LAYOUT_CLASS_DESCRIPTOR)
}

internal val BytecodePatchContext.nextGenWatchLayoutFullscreenModeMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("I")
    opcodes(
        Opcode.INVOKE_DIRECT,
    )
    definingClass(NEXT_GEN_WATCH_LAYOUT_CLASS_DESCRIPTOR)
    custom {
        containsLiteralInstruction(32)
    }
}


