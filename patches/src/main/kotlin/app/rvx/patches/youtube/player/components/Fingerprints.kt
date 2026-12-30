@file:Suppress("SpellCheckingInspection")

package app.rvx.patches.youtube.player.components

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR
import app.rvx.patches.youtube.utils.resourceid.componentLongClickListener
import app.rvx.patches.youtube.utils.resourceid.darkBackground
import app.rvx.patches.youtube.utils.resourceid.donationCompanion
import app.rvx.patches.youtube.utils.resourceid.easySeekEduContainer
import app.rvx.patches.youtube.utils.resourceid.endScreenElementLayoutCircle
import app.rvx.patches.youtube.utils.resourceid.endScreenElementLayoutIcon
import app.rvx.patches.youtube.utils.resourceid.endScreenElementLayoutVideo
import app.rvx.patches.youtube.utils.resourceid.offlineActionsVideoDeletedUndoSnackbarText
import app.rvx.patches.youtube.utils.resourceid.seekEasyHorizontalTouchOffsetToStartScrubbing
import app.rvx.patches.youtube.utils.resourceid.suggestedAction
import app.rvx.patches.youtube.utils.resourceid.tapBloomView
import app.rvx.patches.youtube.utils.resourceid.touchArea
import app.rvx.patches.youtube.utils.resourceid.verticalTouchOffsetToEnterFineScrubbing
import app.rvx.patches.youtube.utils.resourceid.verticalTouchOffsetToStartFineScrubbing
import app.rvx.patches.youtube.utils.resourceid.videoZoomSnapIndicator
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.containsLiteralInstruction
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.horizontalTouchOffsetConstructorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    instructions(literal(seekEasyHorizontalTouchOffsetToStartScrubbing))
}

internal val BytecodePatchContext.nextGenWatchLayoutMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes()
    custom handler@{
        val method = this
        if (method.definingClass != "Lcom/google/android/apps/youtube/app/watch/nextgenwatch/ui/NextGenWatchLayout;")
            return@handler false

        method.indexOfFirstInstruction {
            getReference<MethodReference>()?.name == "booleanValue"
        } >= 0
    }
}

internal const val RESTORE_SLIDE_TO_SEEK_FEATURE_FLAG = 45411329L

/**
 * This value restores the 'Slide to seek' behavior.
 * Deprecated in YouTube v19.18.41+.
 */
internal val BytecodePatchContext.restoreSlideToSeekBehaviorMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    opcodes(
        Opcode.MOVE_RESULT,
    )
    instructions(literal(RESTORE_SLIDE_TO_SEEK_FEATURE_FLAG))
}

internal fun ClassDef.getSlideToSeekMotionEventMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes("Landroid/view/View;", "Landroid/view/MotionEvent;")
    opcodes(
        Opcode.SUB_FLOAT_2ADDR,
        Opcode.INVOKE_VIRTUAL, // SlideToSeek Boolean method
        Opcode.MOVE_RESULT,
        Opcode.IF_NEZ,
        Opcode.IGET_OBJECT, // insert index
        Opcode.INVOKE_VIRTUAL,
    )
}

internal const val SPEED_OVERLAY_FEATURE_FLAG = 45411330L

/**
 * This value disables 'Playing at 2x speed' while holding down.
 * Deprecated in YouTube v19.18.41+.
 */
internal val BytecodePatchContext.speedOverlayMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    opcodes(
        Opcode.MOVE_RESULT,
    )
    instructions(literal(SPEED_OVERLAY_FEATURE_FLAG))
}

internal const val SPEED_OVERLAY_LEGACY_FEATURE_FLAG = 45411328L

/**
 * This value is the key for the playback speed overlay value.
 * Deprecated in YouTube v19.18.41+.
 */
internal val BytecodePatchContext.speedOverlayFloatValueMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    opcodes(
        Opcode.DOUBLE_TO_FLOAT,
    )
    instructions(literal(SPEED_OVERLAY_LEGACY_FEATURE_FLAG))
}

internal val BytecodePatchContext.speedOverlayTextValueMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.CONST_WIDE_HIGH16,
    )
    custom {
        val method = this
        method.indexOfFirstInstruction {
            getReference<MethodReference>()?.toString() == "Ljava/math/BigDecimal;->signum()I"
        } >= 0
    }
}

internal val BytecodePatchContext.crowdfundingBoxMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IPUT_OBJECT,
    )
    instructions(literal(donationCompanion))
}

internal fun ClassDef.getDoubleTapInfoConstructorMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    parameterTypes("Landroid/view/MotionEvent;", "I", "Z", "Lj\$/time/Duration;")
}

internal val BytecodePatchContext.doubleTapInfoFloatMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("I")
    parameterTypes("I", "I", "Z")
    instructions(1051372203L())
    instructions(literal(2.0f.toRawBits().toLong()))
}

internal fun ClassDef.getDoubleTapInfoGetSeekSourceMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes("Z")
    opcodes(
        Opcode.IF_EQZ,
        Opcode.SGET_OBJECT,
    )
}

internal val BytecodePatchContext.endScreenElementLayoutCircleMethodMatch by composingFirstMethod {
    returnType("Landroid/view/View;")
    opcodes(
        Opcode.CONST,
        Opcode.CONST_4,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.CHECK_CAST,
    )
    instructions(literal(endScreenElementLayoutCircle))
}

internal val BytecodePatchContext.endScreenElementLayoutIconMethodMatch by composingFirstMethod {
    returnType("Landroid/view/View;")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.CHECK_CAST,
    )
    instructions(literal(endScreenElementLayoutIcon))
}

internal val BytecodePatchContext.endScreenElementLayoutVideoMethodMatch by composingFirstMethod {
    returnType("Landroid/view/View;")
    opcodes(
        Opcode.CONST,
        Opcode.CONST_4,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.CHECK_CAST,
    )
    instructions(literal(endScreenElementLayoutVideo))
}

internal val BytecodePatchContext.endScreenPlayerResponseModelMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    custom {
        val classDef = immutableClassDef
        val method = this
        classDef.methods.count() == 5
                && method.containsLiteralInstruction(0)
                && method.containsLiteralInstruction(5)
                && method.containsLiteralInstruction(8)
                && method.indexOfFirstInstruction {
            getReference<FieldReference>()?.type == PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR
        } >= 0
    }
}

/**
 * ~ YouTube 20.11
 */
internal fun ClassDef.getFilmStripOverlayConfigMethodMatch() = firstMethodComposite {
    returnType("Z")
    parameterTypes()
    instructions(45381958L())
}

internal fun ClassDef.getFilmStripOverlayInteractionMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Z")
    parameterTypes("L")
}

internal val BytecodePatchContext.filmStripOverlayEnterParentMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    instructions(literal(verticalTouchOffsetToEnterFineScrubbing))
}

/**
 * YouTube 20.12 ~
 */
internal fun ClassDef.getFilmStripOverlayMotionEventPrimaryMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/MotionEvent;")
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_INTERFACE,
    )
}

/**
 * YouTube 20.12 ~
 */
internal fun ClassDef.getFilmStripOverlayMotionEventSecondaryMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes("Landroid/view/MotionEvent;")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.IF_EQZ,
        Opcode.NEG_FLOAT,
    )
}

internal val BytecodePatchContext.filmStripOverlayStartParentMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    instructions(literal(verticalTouchOffsetToStartFineScrubbing))
}

internal fun ClassDef.getFilmStripOverlayPreviewMethodMatch() = firstMethodComposite {
    returnType("Z")
    parameterTypes("F")
    opcodes(
        Opcode.SUB_FLOAT,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT,
    )
}

internal const val FILM_STRIP_OVERLAY_V2_FEATURE_FLAG = 45420198L

internal val BytecodePatchContext.filmStripOverlayConfigV2MethodMatch by composingFirstMethod {
    instructions(literal(FILM_STRIP_OVERLAY_V2_FEATURE_FLAG))
}

internal val BytecodePatchContext.infoCardsIncognitoMethodMatch by composingFirstMethodByStrings("vibrator") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Ljava/lang/Boolean;")
    parameterTypes("L", "J")
    opcodes(
        Opcode.IGET_BOOLEAN,
    )
}

internal val BytecodePatchContext.linearLayoutManagerItemCountsMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.FINAL)
    returnType("I")
    parameterTypes("L", "L", "L", "Z")
    opcodes(
        Opcode.IF_NEZ,
        Opcode.IF_LEZ,
        Opcode.INVOKE_VIRTUAL,
    )
    definingClass("Landroid/support/v7/widget/LinearLayoutManager;")
}

internal val BytecodePatchContext.lithoComponentOnClickListenerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.STATIC)
    returnType("V")
    parameterTypes("L")
    instructions(literal(componentLongClickListener))
}

internal val BytecodePatchContext.engagementPanelPlaylistSyntheticMethodMatch by composingFirstMethodByStrings("engagement-panel-playlist") {
    custom {
        immutableClassDef.interfaces.contains("Landroid/view/View${'$'}OnClickListener;")
    }
}

internal val BytecodePatchContext.offlineActionsOnClickListenerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Ljava/lang/String;")
    instructions(literal(offlineActionsVideoDeletedUndoSnackbarText))
}

internal val BytecodePatchContext.quickSeekOverlayMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes()
    instructions(literal(darkBackground))
    instructions(literal(tapBloomView))
}

/**
 * YouTube 18.39 - 20.02
 */
internal val BytecodePatchContext.seekEduContainerMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(easySeekEduContainer))
}

/**
 * YouTube 18.39 - 20.02
 */
internal val BytecodePatchContext.playerEduOverlayFeatureFlagMethodMatch by composingFirstMethod {
    returnType("Z")
    instructions(45427491L())
}

internal val BytecodePatchContext.suggestedActionsMethodMatch by composingFirstMethod {
    returnType("V")
    opcodes(
        Opcode.CONST,
        Opcode.CONST_4,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
    )
    instructions(literal(suggestedAction))
}

internal val BytecodePatchContext.touchAreaOnClickListenerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    instructions(literal(touchArea))
}

internal val BytecodePatchContext.videoZoomSnapIndicatorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    instructions(literal(videoZoomSnapIndicator))
}

internal fun ClassDef.getWatermarkMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "L")
    opcodes(
        Opcode.IF_EQZ,
        Opcode.IGET_OBJECT,
        Opcode.IGET_BOOLEAN,
    )
}

internal val BytecodePatchContext.watermarkParentMethodMatch by composingFirstMethodByStrings("player_overlay_in_video_programming") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
}
