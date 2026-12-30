package app.rvx.patches.music.layout.overlayfilter

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.music.utils.resourceid.designBottomSheetDialog
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.designBottomSheetDialogMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.IF_NEZ,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
    )
    instructions(literal(designBottomSheetDialog))
}
