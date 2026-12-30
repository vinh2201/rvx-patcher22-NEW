package app.rvx.patches.music.actionbar.components

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.music.utils.resourceid.elementsLottieAnimationViewTagId
import app.rvx.patches.music.utils.resourceid.likeDislikeContainer
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.actionBarComponentMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "L")
    opcodes(
        Opcode.AND_INT_LIT16,
        Opcode.IF_EQZ,
        Opcode.IGET_OBJECT,
        Opcode.IF_NEZ,
        Opcode.SGET_OBJECT,
        Opcode.SGET_OBJECT,
    )
    instructions(99180L())
}

internal val BytecodePatchContext.likeDislikeContainerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    instructions(literal(likeDislikeContainer))
}

internal val BytecodePatchContext.lottieAnimationViewTagMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PROTECTED, AccessFlags.FINAL)
    returnType("V")
    opcodes(
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
    )
    instructions(literal(elementsLottieAnimationViewTagId))
}

internal val BytecodePatchContext.commandResolverMethodMatch by composingFirstMethodByStrings("CommandResolver threw exception during resolution") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes("L", "L", "Ljava/util/Map;")
}

internal val BytecodePatchContext.offlineVideoEndpointMethodMatch by composingFirstMethodByStrings("Object is not an offlineable video: %s") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "Ljava/util/Map;")
}
