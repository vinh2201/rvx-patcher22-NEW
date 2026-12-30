package app.rvx.patches.music.flyoutmenu.components

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.music.utils.resourceid.endButtonsContainer
import app.rvx.patches.music.utils.resourceid.touchOutside
import app.rvx.patches.music.utils.resourceid.trimSilenceSwitch
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.endButtonsContainerMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(endButtonsContainer))
}

internal val BytecodePatchContext.menuItemMethodMatch by composingFirstMethodByStrings("toggleMenuItemMutations") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.CHECK_CAST,
        Opcode.INVOKE_DIRECT,
        Opcode.MOVE_RESULT_OBJECT,
    )
}

internal fun ClassDef.getScreenWidthMethodMatch() = firstMethodComposite {
    returnType("Z")
    parameterTypes("L")
    opcodes(
        Opcode.IF_LT,
    )
    instructions(600L())
}

internal val BytecodePatchContext.screenWidthParentMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Landroid/graphics/Bitmap;")
    custom {
        val method = this
        method.indexOfFirstInstructionReversed {
            opcode == Opcode.INVOKE_VIRTUAL &&
                    getReference<MethodReference>()?.name == "destroyDrawingCache"
        } >= 0
    }
}

internal val BytecodePatchContext.sleepTimerMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    instructions(45372767L())
}

internal val BytecodePatchContext.touchOutsideMethodMatch by composingFirstMethod {
    returnType("Landroid/view/View;")
    instructions(literal(touchOutside))
}

internal const val TRIM_SILENCE_FEATURE_FLAG = 45619123L

internal val BytecodePatchContext.trimSilenceConfigMethodMatch by composingFirstMethod {
    returnType("Z")
    instructions(literal(TRIM_SILENCE_FEATURE_FLAG))
}

internal val BytecodePatchContext.trimSilenceSwitchMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    instructions(literal(trimSilenceSwitch))
}