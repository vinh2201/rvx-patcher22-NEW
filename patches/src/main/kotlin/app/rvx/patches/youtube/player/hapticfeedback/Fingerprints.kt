package app.rvx.patches.youtube.player.hapticfeedback

import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.markerHapticsMethodMatch by composingFirstMethodByStrings("Failed to execute markers haptics vibrate.") {
    returnType("V")
}

internal val BytecodePatchContext.scrubbingHapticsMethodMatch by composingFirstMethodByStrings("Failed to haptics vibrate for fine scrubbing.") {
    returnType("V")
}

internal val BytecodePatchContext.seekHapticsMethodMatch by composingFirstMethodByStrings("Failed to easy seek haptics vibrate.") {
    returnType("V")
    opcodes(
        Opcode.SGET,
    )
    name("run")
}

internal val BytecodePatchContext.seekUndoHapticsMethodMatch by composingFirstMethodByStrings("Failed to execute seek undo haptics vibrate.") {
    returnType("V")
}

internal val BytecodePatchContext.zoomHapticsMethodMatch by composingFirstMethodByStrings("Failed to haptics vibrate for video zoom") {
    returnType("V")
}
