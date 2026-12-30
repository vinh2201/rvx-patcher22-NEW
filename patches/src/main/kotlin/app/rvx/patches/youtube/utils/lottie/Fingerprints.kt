package app.rvx.patches.youtube.utils.lottie

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.definingClass
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val LOTTIE_ANIMATION_VIEW_CLASS_DESCRIPTOR =
    "Lcom/airbnb/lottie/LottieAnimationView;"

internal val BytecodePatchContext.setAnimationMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("I")
    opcodes(
        Opcode.IF_EQZ,
        Opcode.NEW_INSTANCE,
        Opcode.NEW_INSTANCE,
    )
    definingClass(LOTTIE_ANIMATION_VIEW_CLASS_DESCRIPTOR)
}