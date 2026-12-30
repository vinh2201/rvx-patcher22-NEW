package app.rvx.patches.youtube.video.playback

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import app.rvx.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal val BytecodePatchContext.deviceDimensionsModelToStringMethodMatch by composingFirstMethodByStrings(
    "minh.",
    ";maxh.",
) {
    returnType("L")
}

internal fun ClassDef.getPlaybackSpeedChangedFromRecyclerViewMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes("L")
    opcodes(
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IGET,
        Opcode.INVOKE_VIRTUAL,
    )
    custom {
        val method = this
        method.indexOfFirstInstruction {
            opcode == Opcode.IGET &&
                    getReference<FieldReference>()?.type == "F"
        } >= 0
    }
}

internal val BytecodePatchContext.mediaLibPlayerLoadVideoMethodMatch by composingFirstMethodByStrings("Volume: %f") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    opcodes(
        Opcode.CONST_HIGH16,
    )
    custom {
        indexOfPlaybackSpeedInstruction(this) >= 0
    }
}

internal fun indexOfPlaybackSpeedInstruction(method: Method, startIndex: Int = 0) =
    method.indexOfFirstInstruction(startIndex) {
        opcode == Opcode.IGET &&
                getReference<FieldReference>()?.type == "F"
    }

internal val BytecodePatchContext.qualityChangedFromRecyclerViewMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes("L")
    opcodes(
        Opcode.IGET, // Video resolution int (human readable).
        Opcode.IGET_OBJECT, // Video resolution string (human readable).
        Opcode.IGET_BOOLEAN,
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_DIRECT,
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.GOTO,
        Opcode.CONST_4,
        Opcode.IF_NE,
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IGET,
    )
}

internal fun ClassDef.getQualityMenuViewInflateOnItemClickMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    name("onItemClick")
    custom {
        indexOfContextInstruction(this) >= 0
    }
}

internal fun indexOfContextInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        opcode == Opcode.IGET_OBJECT &&
                getReference<FieldReference>()?.type == "Landroid/content/Context;"
    }


internal val BytecodePatchContext.videoQualityItemOnClickParentMethodMatch by composingFirstMethodByStrings("VIDEO_QUALITIES_MENU_BOTTOM_SHEET_FRAGMENT") {
    returnType("V")
}

internal fun ClassDef.getVideoQualityItemOnClickMethodMatch() = firstMethodComposite {
    returnType("V")
    parameterTypes("Landroid/widget/AdapterView;", "Landroid/view/View;", "I", "J")
    name("onItemClick")
}

internal val BytecodePatchContext.vp9CapabilityMethodMatch by composingFirstMethodByStrings(
    "vp9_supported",
    "video/x-vnd.on2.vp9",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
}
