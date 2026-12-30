package app.rvx.patches.music.utils.sponsorblock

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.music.utils.resourceid.inlineTimeBarAdBreakMarkerColor
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.musicPlaybackControlsTimeBarDrawMethodMatch by composingFirstMethod {
    returnType("V")
    definingClass("/MusicPlaybackControlsTimeBar;")
    name("draw")
}

internal val BytecodePatchContext.musicPlaybackControlsTimeBarOnMeasureMethodMatch by composingFirstMethod {
    returnType("V")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.INVOKE_VIRTUAL,
        Opcode.RETURN_VOID,
    )
    definingClass("/MusicPlaybackControlsTimeBar;")
    name("onMeasure")
}

internal fun ClassDef.getRectangleFieldInvalidatorMethodMatch() = firstMethodComposite {
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_WIDE,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_WIDE,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_WIDE,
    )
    custom {
        indexOfInvalidateInstruction(this) >= 0
    }
}

internal fun indexOfInvalidateInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        getReference<MethodReference>()?.name == "invalidate"
    }

internal val BytecodePatchContext.seekBarConstructorMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(inlineTimeBarAdBreakMarkerColor))
}

internal fun ClassDef.getSeekbarOnDrawMethodMatch() = firstMethodComposite {
    name("onDraw")
}