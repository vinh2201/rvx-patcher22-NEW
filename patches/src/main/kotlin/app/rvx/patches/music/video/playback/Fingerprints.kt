package app.rvx.patches.music.video.playback

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.music.utils.resourceid.qualityAuto
import app.rvx.util.composingFirstMethodByStrings
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.userQualityChangeMethodMatch by composingFirstMethodByStrings("VIDEO_QUALITIES_MENU_BOTTOM_SHEET_FRAGMENT") {
    returnType("V")
    opcodes(
        Opcode.CONST_STRING,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IF_EQZ,
        Opcode.CHECK_CAST,
    )
}

internal val BytecodePatchContext.videoQualityListMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.INVOKE_INTERFACE,
        Opcode.RETURN_VOID,
    )
    instructions(literal(qualityAuto))
}