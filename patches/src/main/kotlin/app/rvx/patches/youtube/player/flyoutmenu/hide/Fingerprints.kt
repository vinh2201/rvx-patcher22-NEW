package app.rvx.patches.youtube.player.flyoutmenu.hide

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.YOUTUBE_VIDEO_QUALITY_CLASS_TYPE
import app.rvx.patches.youtube.utils.indexOfAddHeaderViewInstruction
import app.rvx.patches.youtube.utils.resourceid.bottomSheetFooterText
import app.rvx.patches.youtube.utils.resourceid.subtitleMenuSettingsFooterInfo
import app.rvx.patches.youtube.utils.resourceid.videoQualityBottomSheet
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.containsLiteralInstruction
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal val BytecodePatchContext.advancedQualityBottomSheetMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes("L", "L", "L")
    custom {
        val method = this
        if (!method.containsLiteralInstruction(videoQualityBottomSheet)) {
            return@custom false
        }
        if (indexOfAddHeaderViewInstruction(method) < 0) {
            return@custom false
        }
        val implementation = method.implementation
            ?: return@custom false

        implementation.instructions.elementAt(0).opcode == Opcode.IGET_OBJECT
    }
}

internal val BytecodePatchContext.captionsBottomSheetMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    instructions(literal(bottomSheetFooterText))
    instructions(literal(subtitleMenuSettingsFooterInfo))
}

internal fun ClassDef.getCurrentVideoFormatConstructorMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    custom {
        indexOfVideoQualitiesInstruction(this) >= 0
    }
}

internal fun indexOfVideoQualitiesInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.IPUT_OBJECT &&
                getReference<FieldReference>()?.type == "[$YOUTUBE_VIDEO_QUALITY_CLASS_TYPE"
    }

internal val BytecodePatchContext.currentVideoFormatToStringMethodMatch by composingFirstMethodByStrings("currentVideoFormat=") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Ljava/lang/String;")
    parameterTypes()
    name("toString")
}

/**
 * This fingerprint is compatible with YouTube v18.39.xx+
 */
internal val BytecodePatchContext.pipModeConfigMethodMatch by composingFirstMethod {
    instructions(45427407L())
}

internal const val SLEEP_TIMER_CONSTRUCTOR_FEATURE_FLAG = 45640654L

internal val BytecodePatchContext.sleepTimerConstructorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    instructions(literal(SLEEP_TIMER_CONSTRUCTOR_FEATURE_FLAG))
}

internal const val SLEEP_TIMER_FEATURE_FLAG = 45630421L

internal val BytecodePatchContext.sleepTimerMethodMatch by composingFirstMethod {
    returnType("Z")
    instructions(literal(SLEEP_TIMER_FEATURE_FLAG))
}
