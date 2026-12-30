package app.rvx.patches.music.ads.general

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.music.utils.resourceid.buttonContainer
import app.rvx.patches.music.utils.resourceid.floatingLayout
import app.rvx.patches.music.utils.resourceid.modernDialogBackground
import app.rvx.patches.music.utils.resourceid.musicNotifierShelf
import app.rvx.patches.music.utils.resourceid.privacyTosFooter
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.accountMenuFooterMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    opcodes(
        Opcode.CONST,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.CHECK_CAST,
        Opcode.INVOKE_VIRTUAL,
        Opcode.IGET_OBJECT,
    )
    instructions(literal(privacyTosFooter))
}

internal val BytecodePatchContext.floatingLayoutMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    parameterTypes()
    instructions(literal(floatingLayout))
}

internal val BytecodePatchContext.getPremiumDialogParentMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PROTECTED)
    returnType("Landroid/graphics/drawable/Drawable;")
    parameterTypes("Landroid/content/Context;")
    instructions(literal(modernDialogBackground))
}

internal fun ClassDef.getGetPremiumDialogMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/app/Dialog;")
    parameterTypes("Landroid/os/Bundle;")
    custom {
        indexOfSetContentViewInstruction(this) >= 0
    }
}

internal fun indexOfSetContentViewInstruction(method: Method) =
    method.indexOfFirstInstruction {
        getReference<MethodReference>()?.toString() == "Landroid/app/Dialog;->setContentView(Landroid/view/View;)V"
    }

internal val BytecodePatchContext.getPremiumTextViewMethodMatch by composingFirstMethodByStrings("FEmusic_history") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.IGET_BOOLEAN,
        Opcode.CONST_4,
        Opcode.IF_EQZ,
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_STATIC,
    )
}

internal val BytecodePatchContext.notifierShelfMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    instructions(literal(musicNotifierShelf))
    instructions(literal(buttonContainer))
}