package app.rvx.patches.shared.ads

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.shared.extension.Constants.PATCHES_PATH
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val EXTENSION_CLASS_DESCRIPTOR =
    "$PATCHES_PATH/FullscreenAdsPatch;"

internal val BytecodePatchContext.customDialogOnBackPressedParentMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("L")
    custom {
        val classDef = immutableClassDef
        val method = this
        classDef.superclass == "Landroid/app/Dialog;" &&
                method.indexOfFirstInstruction {
                    opcode == Opcode.INVOKE_SUPER &&
                            getReference<MethodReference>()?.toString() == "Landroid/app/Dialog;->onBackPressed()V"
                } >= 0
    }
}

internal fun ClassDef.getCustomDialogOnBackPressedMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    name("onBackPressed")
}

internal val BytecodePatchContext.fullscreenAdsPatchMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.STATIC)
    definingClass(EXTENSION_CLASS_DESCRIPTOR)
    name("closeDialog")
}

internal val BytecodePatchContext.interstitialsContainerMethodMatch by composingFirstMethodByStrings("overlay_controller_param") {
    returnType("V")
    instructions(literal(interstitialsContainer))
}

/**
 * Simply injecting into [videoAdsMethodMatch] can block video ads.
 *
 * Nevertheless, if this Method is not injected,
 * Video ad stream is downloaded, consuming unnecessary network resources.
 */
internal val BytecodePatchContext.playerBytesAdLayoutMethodMatch by composingFirstMethodByStrings("Bootstrapped layout construction resulted in non PlayerBytesLayout. PlayerAds count: ") {
    returnType("V")
    parameterTypes("L")
}

internal val BytecodePatchContext.showDialogCommandMethodMatch by composingFirstMethod {
    // YouTube 18.43 / YouTube Music 6.26 and earlier has a different first parameter.
    // Since this fingerprint is somewhat weak, work around by checking for both method parameter signatures.
    returnType("V")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.IGET, // get dialog code
    )
    instructions(literal(slidingDialogAnimation))
    custom {
        // YouTube 18.43 / YouTube Music 6.26 and earlier parameters are: "L", "L"
        // YouTube 18.44+ / YouTube Music 6.27+ parameters are "[B", "L"
        val parameterTypes = parameterTypes

        parameterTypes.size == 2 && parameterTypes[1].startsWith("L")
    }
}

internal val BytecodePatchContext.videoAdsMethodMatch by composingFirstMethodByStrings(
    "markFillRequested",
    "requestEnterSlot",
) {
    returnType("V")
}

/**
 * This method seems to be deprecated, but I'm not sure.
 */
internal val BytecodePatchContext.videoAdsLegacyMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.CONST_WIDE_16,
        Opcode.IPUT_WIDE,
        Opcode.CONST_WIDE_16,
        Opcode.IPUT_WIDE,
        Opcode.IPUT_WIDE,
        Opcode.IPUT_WIDE,
        Opcode.IPUT_WIDE,
        Opcode.CONST_4,
    )
    instructions(4L())
}
