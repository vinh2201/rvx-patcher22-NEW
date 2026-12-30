package app.rvx.patches.youtube.swipe.controls

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.extension.Constants.EXTENSION_PATH
import app.rvx.patches.youtube.utils.resourceid.autoNavScrollCancelPadding
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.containsLiteralInstruction
import app.rvx.util.exactAccessFlags
import app.rvx.util.fuzzyOpcodes
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.hdrBrightnessMethodMatch by composingFirstMethodByStrings("mediaViewambientBrightnessSensor") {
    returnType("V")
}

internal val BytecodePatchContext.swipeControlsHostActivityMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    parameterTypes()
    custom {
        immutableClassDef.type == "$EXTENSION_PATH/swipecontrols/SwipeControlsHostActivity;"
    }
}

internal const val SWIPE_TO_SWITCH_VIDEO_FEATURE_FLAG = 45631116L

/**
 * This fingerprint is compatible with YouTube v19.19.39+
 */
internal val BytecodePatchContext.swipeToSwitchVideoMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(SWIPE_TO_SWITCH_VIDEO_FEATURE_FLAG))
}

internal const val WATCH_PANEL_GESTURES_PRIMARY_FEATURE_FLAG = 45372793L

/**
 * This fingerprint is compatible with YouTube v18.29.38 ~ v19.34.42
 */
internal val BytecodePatchContext.watchPanelGesturesMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(WATCH_PANEL_GESTURES_PRIMARY_FEATURE_FLAG))
}

internal val BytecodePatchContext.watchPanelGesturesAlternativeMethodMatch by composingFirstMethod {
    instructions(literal(autoNavScrollCancelPadding))
}

internal const val WATCH_PANEL_GESTURES_SECONDARY_FEATURE_FLAG = 45619395L

/**
 * Watch panel gestures in channel bar
 * This fingerprint is compatible with YouTube v19.15.36 ~
 */
internal val BytecodePatchContext.watchPanelGesturesChannelBarMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes("Landroid/view/MotionEvent;")
    definingClass("/NextGenWatchLayout;")
    name("onInterceptTouchEvent")
    custom {
        containsLiteralInstruction(WATCH_PANEL_GESTURES_SECONDARY_FEATURE_FLAG)
    }
}

/**
 * fuzzyPatternScanThreshold is required to maintain compatibility with YouTube v18.29.38 ~ v18.32.39.
 *
 * TODO: Remove fuzzyPatternScanThreshold if support for YouTube v18.29.38 to v18.32.39 is dropped.
 */
internal val BytecodePatchContext.playerGestureConfigSyntheticMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Ljava/lang/Object;")
    fuzzyOpcodes(
        threshold = 5,
        Opcode.SGET_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.IF_EQZ,
        Opcode.IF_EQZ,
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_VIRTUAL, // playerGestureConfig.downAndOutLandscapeAllowed
        Opcode.MOVE_RESULT,
        Opcode.CHECK_CAST,
        Opcode.IPUT_BOOLEAN,
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_VIRTUAL, // playerGestureConfig.downAndOutPortraitAllowed
        Opcode.MOVE_RESULT,
        Opcode.IPUT_BOOLEAN,
        Opcode.RETURN_VOID,
    )
    custom {
        // This this is always called "a" because this kind of class always has a single this.
        name == "a" &&
                immutableClassDef.methods.count() == 2 &&
                indexOfPlayerConfigModelBooleanInstruction(this) >= 0
    }
}

internal fun indexOfPlayerConfigModelBooleanInstruction(
    method: Method,
    startIndex: Int = 0
) = method.indexOfFirstInstruction(startIndex) {
    val reference = getReference<MethodReference>()
    opcode == Opcode.INVOKE_VIRTUAL &&
            reference?.definingClass == "Lcom/google/android/libraries/youtube/innertube/model/media/PlayerConfigModel;" &&
            reference.parameterTypes.isEmpty() &&
            reference.returnType == "Z"
}