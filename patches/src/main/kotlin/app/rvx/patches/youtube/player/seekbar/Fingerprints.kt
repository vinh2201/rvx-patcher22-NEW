package app.rvx.patches.youtube.player.seekbar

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
import app.rvx.patches.youtube.utils.resourceid.inlineTimeBarLiveSeekAbleRange
import app.rvx.patches.youtube.utils.resourceid.reelTimeBarPlayedColor
import app.rvx.patches.youtube.utils.resourceid.ytStaticBrandRed
import app.rvx.patches.youtube.utils.resourceid.ytTextSecondary
import app.rvx.patches.youtube.utils.resourceid.ytYoutubeMagenta
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.containsLiteralInstruction
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.shortsSeekbarColorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    instructions(literal(reelTimeBarPlayedColor))
}

internal val BytecodePatchContext.controlsOverlayStyleMethodMatch by composingFirstMethodByStrings(
    "YOUTUBE",
    "PREROLL",
    "POSTROLL",
) {
    opcodes(
        Opcode.CONST_HIGH16,
    )
    definingClass("/ControlsOverlayStyle;")
}

internal const val PLAYER_SEEKBAR_GRADIENT_FEATURE_FLAG = 45617850L

internal val BytecodePatchContext.playerSeekbarGradientConfigMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    instructions(literal(PLAYER_SEEKBAR_GRADIENT_FEATURE_FLAG))
}

internal val BytecodePatchContext.playerSeekbarHandleColorPrimaryMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    parameterTypes("Landroid/content/Context;")
    instructions(literal(ytTextSecondary))
    instructions(literal(ytStaticBrandRed))
}

internal val BytecodePatchContext.playerSeekbarHandleColorSecondaryMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    parameterTypes("Landroid/content/Context;")
    instructions(literal(inlineTimeBarLiveSeekAbleRange))
    instructions(literal(ytStaticBrandRed))
}

internal val BytecodePatchContext.watchHistoryMenuUseProgressDrawableMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    instructions(literal(-1712394514))
}

internal val BytecodePatchContext.lithoLinearGradientMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.STATIC)
    returnType("Landroid/graphics/LinearGradient;")
    parameterTypes("F", "F", "F", "F", "[I", "[F")
}

/**
 * YouTube 19.49+
 */
internal val BytecodePatchContext.playerLinearGradientMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Landroid/graphics/LinearGradient;")
    parameterTypes("I", "I", "I", "I", "Landroid/content/Context;", "I")
    opcodes(
        Opcode.FILLED_NEW_ARRAY,
        Opcode.MOVE_RESULT_OBJECT,
    )
    instructions(literal(ytYoutubeMagenta))
}

/**
 * YouTube 19.25 - 19.47
 */
internal val BytecodePatchContext.playerLinearGradientLegacyMethodMatch by composingFirstMethod {
    returnType("V")
    opcodes(
        Opcode.FILLED_NEW_ARRAY,
        Opcode.MOVE_RESULT_OBJECT,
    )
    instructions(literal(ytYoutubeMagenta))
}

internal const val launchScreenLayoutTypeLotteFeatureLegacyFlag = 268507948L
internal const val launchScreenLayoutTypeLotteFeatureFlag = 1073814316L

internal val BytecodePatchContext.launchScreenLayoutTypeMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    custom {
        val firstParameter = parameterTypes.firstOrNull()
        // 19.25 - 19.45
        (firstParameter == "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;"
                || firstParameter == "Landroid/app/Activity;") // 19.46+
                && (containsLiteralInstruction(launchScreenLayoutTypeLotteFeatureLegacyFlag)
                || containsLiteralInstruction(launchScreenLayoutTypeLotteFeatureFlag))
    }
}

internal val BytecodePatchContext.seekbarTappingMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes("Landroid/view/MotionEvent;")
    name("onTouchEvent")
    custom {
        val classDef = immutableClassDef
        val method = this
        classDef.interfaces.contains("Landroid/view/View${'$'}OnLayoutChangeListener;") &&
                classDef.fields.find { it.type == "[Lcom/google/android/libraries/youtube/player/features/overlay/timebar/TimelineMarker;" } != null &&
                indexOfPointInstruction(method) >= 0
    }
}

internal fun indexOfPointInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        opcode == Opcode.INVOKE_DIRECT &&
                getReference<MethodReference>()?.toString() == "Landroid/graphics/Point;-><init>(II)V"
    }

internal val BytecodePatchContext.seekbarThumbnailsQualityMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    instructions(45399684L())
}

internal val BytecodePatchContext.thumbnailPreviewConfigMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    instructions(45398577L())
}

internal fun ClassDef.getTimeCounterMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.SUB_LONG_2ADDR,
        Opcode.IGET_WIDE,
        Opcode.SUB_LONG_2ADDR,
    )
}

internal val BytecodePatchContext.timelineMarkerArrayMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("[Lcom/google/android/libraries/youtube/player/features/overlay/timebar/TimelineMarker;", String::startsWith)
}
