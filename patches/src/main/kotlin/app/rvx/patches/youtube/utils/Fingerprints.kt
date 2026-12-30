package app.rvx.patches.youtube.utils

import app.revanced.patcher.after
import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instruction
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.player.components.playerComponentsPatch
import app.rvx.patches.youtube.utils.resourceid.autoNavPreviewStub
import app.rvx.patches.youtube.utils.resourceid.autoNavToggle
import app.rvx.patches.youtube.utils.resourceid.fadeDurationFast
import app.rvx.patches.youtube.utils.resourceid.inlineTimeBarColorizedBarPlayedColorDark
import app.rvx.patches.youtube.utils.resourceid.inlineTimeBarPlayedNotHighlightedColor
import app.rvx.patches.youtube.utils.resourceid.insetOverlayViewLayout
import app.rvx.patches.youtube.utils.resourceid.menuItemView
import app.rvx.patches.youtube.utils.resourceid.playerControlNextButtonTouchArea
import app.rvx.patches.youtube.utils.resourceid.playerControlPreviousButtonTouchArea
import app.rvx.patches.youtube.utils.resourceid.scrimOverlay
import app.rvx.patches.youtube.utils.resourceid.seekUndoEduOverlayStub
import app.rvx.patches.youtube.utils.resourceid.settingsFragment
import app.rvx.patches.youtube.utils.resourceid.settingsFragmentCairo
import app.rvx.patches.youtube.utils.resourceid.totalTime
import app.rvx.patches.youtube.utils.resourceid.varispeedUnavailableTitle
import app.rvx.patches.youtube.utils.resourceid.videoQualityBottomSheet
import app.rvx.patches.youtube.utils.sponsorblock.sponsorBlockBytecodePatch
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.containsLiteralInstruction
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import app.rvx.util.or
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val YOUTUBE_FORMAT_STREAM_MODEL_CLASS_TYPE =
    "Lcom/google/android/libraries/youtube/innertube/model/media/FormatStreamModel;"

internal const val YOUTUBE_PIVOT_BAR_CLASS_TYPE =
    "Lcom/google/android/libraries/youtube/rendering/ui/pivotbar/PivotBar;"

internal const val YOUTUBE_VIDEO_QUALITY_CLASS_TYPE =
    "Lcom/google/android/libraries/youtube/innertube/model/media/VideoQuality;"

internal val BytecodePatchContext.bottomSheetMenuItemBuilderMethodMatch by composingFirstMethodByStrings("Text missing for BottomSheetMenuItem.") {
    returnType("L")
    parameterTypes("L")
    opcodes(
        Opcode.IGET,
        Opcode.AND_INT_LIT16,
        Opcode.IF_EQZ,
    )
    custom {
        indexOfSpannedCharSequenceInstruction(this) >= 0
    }
}

fun indexOfSpannedCharSequenceInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_STATIC &&
                reference?.parameterTypes?.size == 1 &&
                reference.returnType == "Ljava/lang/CharSequence;"
    }

/**
 * Added in YouTube v19.04.38
 *
 * When this value is TRUE, Cairo Fragment is used.
 * In this case, some of patches may be broken, so set this value to FALSE.
 */
internal const val CAIRO_FRAGMENT_FEATURE_FLAG = 45532100L

internal val BytecodePatchContext.cairoFragmentConfigMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(literal(CAIRO_FRAGMENT_FEATURE_FLAG))
}

internal val BytecodePatchContext.layoutConstructorMethodMatch by composingFirstMethodByStrings("1.0x") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    instructions(literal(autoNavToggle))
    instructions(literal(autoNavPreviewStub))
    instructions(literal(playerControlPreviousButtonTouchArea))
    instructions(literal(playerControlNextButtonTouchArea))
}

internal val BytecodePatchContext.playbackRateBottomSheetBuilderMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.IGET_BOOLEAN,
        Opcode.IF_EQZ,
    )
    instructions(literal(varispeedUnavailableTitle))
}

internal val BytecodePatchContext.playerButtonsResourcesMethodMatch by composingFirstMethod {
    returnType("I")
    parameterTypes("Landroid/content/res/Resources;")
    instructions(17694721L())
}

internal fun ClassDef.getPlayerButtonsVisibilityMethodMatch() = firstMethodComposite {
    returnType("V")
    parameterTypes("Z", "Z")
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_INTERFACE,
    )
}

internal val BytecodePatchContext.playerSeekbarColorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    instructions(literal(inlineTimeBarColorizedBarPlayedColorDark))
    instructions(literal(inlineTimeBarPlayedNotHighlightedColor))
}

internal val BytecodePatchContext.qualityMenuViewInflateMethodMatch by composingFirstMethod {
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

        implementation.instructions.elementAt(0).opcode == Opcode.INVOKE_SUPER
    }
}

internal fun indexOfAddHeaderViewInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.name == "addHeaderView"
    }

internal fun ClassDef.getRollingNumberTextViewAnimationUpdateMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/graphics/Bitmap;")
    opcodes(
        Opcode.NEW_INSTANCE, // bitmap ImageSpan
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
    )
}

/**
 * This fingerprint is compatible with YouTube v18.32.39+
 */
internal val BytecodePatchContext.rollingNumberTextViewMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "F", "F")
    instructions(
        Opcode.IPUT(),
        after(instruction()), // invoke-direct or invoke-virtual
        after(Opcode.IPUT_OBJECT()),
        after(Opcode.IGET_OBJECT()),
        after(Opcode.INVOKE_VIRTUAL()),
        after(Opcode.RETURN_VOID()),
    )
    custom {
        immutableClassDef.superclass == "Landroid/support/v7/widget/AppCompatTextView;"
                || immutableClassDef.superclass == "Lcom/google/android/libraries/youtube/rendering/ui/spec/typography/YouTubeAppCompatTextView;"
    }
}

internal val BytecodePatchContext.scrollTopParentMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    opcodes(
        Opcode.IPUT_OBJECT,
        Opcode.IPUT_OBJECT,
        Opcode.IPUT_OBJECT,
        Opcode.IPUT_OBJECT,
        Opcode.CONST_16,
        Opcode.INVOKE_VIRTUAL,
        Opcode.NEW_INSTANCE,
        Opcode.INVOKE_DIRECT,
        Opcode.IPUT_OBJECT,
        Opcode.RETURN_VOID,
    )
    name("<init>")
}

internal val BytecodePatchContext.seekbarMethodMatch by composingFirstMethodByStrings("timed_markers_width") {
    returnType("V")
}

internal fun ClassDef.getSeekbarOnDrawMethodMatch() = firstMethodComposite {
    name("onDraw")
}

internal fun indexOfGetDrawableInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.toString() == "Landroid/content/res/Resources;->getDrawable(I)Landroid/graphics/drawable/Drawable;"
    }

internal val BytecodePatchContext.settingsFragmentSyntheticMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    opcodes(
        Opcode.INVOKE_VIRTUAL_RANGE,
    )
    instructions(literal(settingsFragment))
    instructions(literal(settingsFragmentCairo))
}

internal val BytecodePatchContext.toolBarButtonMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/MenuItem;")
    instructions(literal(menuItemView))
    custom {
        indexOfGetDrawableInstruction(this) >= 0
    }
}

internal val BytecodePatchContext.totalTimeMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(totalTime))
}

internal val BytecodePatchContext.videoEndMethodMatch by composingFirstMethodByStrings("Attempting to seek during an ad") {
    instructions(45368273L())
}

/**
 * This fingerprint is compatible with all versions of YouTube starting from v18.29.38 to supported versions.
 * This method is invoked only in Shorts.
 * Accurate video information is invoked even when the user moves Shorts upward or downward.
 */
internal val BytecodePatchContext.videoIdShortsMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes(PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR)
    opcodes(
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
    )
    custom {
        val method = this
        if (method.containsLiteralInstruction(45365621L))
            return@custom true

        method.indexOfFirstInstruction {
            getReference<FieldReference>()?.name == "reelWatchEndpoint"
        } >= 0
    }
}

/**
 * Several instructions are added to this method by different patches.
 * Therefore, patches using this fingerprint should not use the [Opcode] pattern,
 * and must access the index through the resourceId.
 *
 * The patches and resourceIds that use this fingerprint are as follows:
 * - [playerComponentsPatch] uses [fadeDurationFast], [scrimOverlay] and [seekUndoEduOverlayStub].
 * - [sponsorBlockBytecodePatch] uses [insetOverlayViewLayout].
 */
internal val BytecodePatchContext.youtubeControlsOverlayMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    // Removed in YouTube 20.09.40+
    // eduOverlayStub,
    // fadeDurationFast,
    instructions(literal(insetOverlayViewLayout))
    // Removed in YouTube 20.02.38+ // seekUndoEduOverlayStub
    instructions(literal(scrimOverlay))
    custom {
        indexOfFocusableInTouchModeInstruction(this) >= 0
    }
}

internal fun indexOfFocusableInTouchModeInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.name == "setFocusableInTouchMode"
    }

const val PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR =
    "Lcom/google/android/libraries/youtube/innertube/model/player/PlayerResponseModel;"