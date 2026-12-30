package app.rvx.patches.youtube.utils.fix.endscreensuggestedvideo

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.opcodes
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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.autoNavConstructorMethodMatch by composingFirstMethodByStrings("main_app_autonav") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
}

internal fun ClassDef.getAutoNavStatusMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes()
}

/**
 * This fingerprint is also compatible with very old YouTube versions.
 * Tested on YouTube v16.40.36, v18.29.38, v19.16.39.
 */
internal val BytecodePatchContext.removeOnLayoutChangeListenerMethodMatch by composingFirstMethod {
    // This is the only reference present in the entire smali.
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.IPUT,
        Opcode.INVOKE_VIRTUAL,
    )
    custom {
        val method = this
        method.indexOfFirstInstruction {
            getReference<MethodReference>()?.toString()
                ?.endsWith("YouTubePlayerOverlaysLayout;->removeOnLayoutChangeListener(Landroid/view/View${'$'}OnLayoutChangeListener;)V") == true
        } >= 0
    }
}