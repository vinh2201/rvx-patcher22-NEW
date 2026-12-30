package app.rvx.patches.music.player.components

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
import app.rvx.patches.music.utils.extension.Constants.PLAYER_CLASS_DESCRIPTOR
import app.rvx.patches.music.utils.playservice.is_7_18_or_greater
import app.rvx.patches.music.utils.resourceid.colorGrey
import app.rvx.patches.music.utils.resourceid.darkBackground
import app.rvx.patches.music.utils.resourceid.inlineTimeBarProgressColor
import app.rvx.patches.music.utils.resourceid.miniPlayerDefaultText
import app.rvx.patches.music.utils.resourceid.miniPlayerMdxPlaying
import app.rvx.patches.music.utils.resourceid.miniPlayerPlayPauseReplayButton
import app.rvx.patches.music.utils.resourceid.miniPlayerViewPager
import app.rvx.patches.music.utils.resourceid.playerViewPager
import app.rvx.patches.music.utils.resourceid.remixGenericButtonSize
import app.rvx.patches.music.utils.resourceid.tapBloomView
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.containsLiteralInstruction
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

const val AUDIO_VIDEO_SWITCH_TOGGLE_VISIBILITY =
    "/AudioVideoSwitcherToggleView;->setVisibility(I)V"

internal const val AUDIO_VIDEO_SWITCH_TOGGLE_FEATURE_FLAG = 45671274L

internal val BytecodePatchContext.audioVideoSwitchToggleFeatureFlagsMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    instructions(literal(AUDIO_VIDEO_SWITCH_TOGGLE_FEATURE_FLAG))
}

internal val BytecodePatchContext.audioVideoSwitchToggleMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    custom {
        val method = this
        method.indexOfFirstInstruction {
            opcode == Opcode.INVOKE_VIRTUAL &&
                    getReference<MethodReference>()
                        ?.toString()
                        ?.endsWith(AUDIO_VIDEO_SWITCH_TOGGLE_VISIBILITY) == true
        } >= 0
    }
}

internal fun ClassDef.getEngagementPanelHeightMethodMatch() = firstMethodComposite {
    // In YouTube Music 7.21.50+, there are two methods with similar structure, so this Opcode pattern must be used.
    returnType("L")
    parameterTypes()
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
    )
    custom {
        val method = this
        AccessFlags.FINAL.isSet(method.accessFlags) &&
                method.containsLiteralInstruction(1) &&
                method.indexOfFirstInstruction {
                    opcode == Opcode.INVOKE_VIRTUAL &&
                            getReference<MethodReference>()?.name == "booleanValue"
                } >= 0
    }
}

internal val BytecodePatchContext.engagementPanelHeightParentMethodMatch by composingFirstMethod {
    returnType("L")
    parameterTypes()
    opcodes(
        Opcode.NEW_ARRAY,
    )
    custom {
        val method = this
        if (method.definingClass.startsWith("Lcom/")) {
            return@custom false
        }
        if (method.returnType == "Ljava/lang/Object;") {
            return@custom false
        }
        if (!AccessFlags.FINAL.isSet(method.accessFlags)) {
            return@custom false
        }
        method.indexOfFirstInstruction {
            opcode == Opcode.CHECK_CAST &&
                    getReference<TypeReference>()?.type == "Lcom/google/android/libraries/youtube/engagementpanel/size/EngagementPanelSizeBehavior;"
        } >= 0
    }
}

internal val BytecodePatchContext.handleSearchRenderedMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("L")
    name("handleSearchRendered")
}

internal fun ClassDef.getHandleSignInEventMethodMatch() = firstMethodComposite {
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.RETURN_VOID,
    )
    name("handleSignInEvent")
}

internal val BytecodePatchContext.interactionLoggingEnumMethodMatch by composingFirstMethodByStrings("INTERACTION_LOGGING_GESTURE_TYPE_SWIPE") {
    returnType("V")
}

internal val BytecodePatchContext.minimizedPlayerMethodMatch by composingFirstMethodByStrings("w_st") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "L")
    opcodes(
        Opcode.MOVE_RESULT,
        Opcode.IF_NEZ,
        Opcode.IF_EQZ,
    )
}

internal val BytecodePatchContext.miniPlayerConstructorMethodMatch by composingFirstMethodByStrings("sharedToggleMenuItemMutations") {
    returnType("V")
    instructions(literal(colorGrey))
    instructions(literal(miniPlayerPlayPauseReplayButton))
}

internal val BytecodePatchContext.miniPlayerDefaultTextMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("Ljava/lang/Object;")
    opcodes(
        Opcode.SGET_OBJECT,
        Opcode.IF_NE,
    )
    instructions(literal(miniPlayerDefaultText))
}

internal val BytecodePatchContext.miniPlayerDefaultViewVisibilityMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/View;", "F")
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.SUB_FLOAT_2ADDR,
        Opcode.SGET_OBJECT,
        Opcode.INVOKE_VIRTUAL,
    )
    name("a")
    custom {
        immutableClassDef.methods.count() == 3
    }
}

internal val BytecodePatchContext.miniPlayerParentMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    instructions(literal(miniPlayerMdxPlaying))
}

internal val BytecodePatchContext.mppWatchWhileLayoutMethodMatch by composingFirstMethod {
    returnType("V")
    opcodes(
        Opcode.NEW_ARRAY,
    )
    instructions(literal(miniPlayerPlayPauseReplayButton))
    custom {
        val method = this
        if (!method.definingClass.endsWith("/MppWatchWhileLayout;")) {
            return@custom false
        }
        if (method.name != "onFinishInflate") {
            return@custom false
        }
        if (!is_7_18_or_greater) {
            return@custom true
        }

        indexOfCallableInstruction(method) >= 0
    }
}

internal fun indexOfCallableInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_VIRTUAL &&
                reference?.returnType == "V" &&
                reference.parameterTypes.size == 1 &&
                reference.parameterTypes.firstOrNull() == "Ljava/util/concurrent/Callable;"
    }

internal val BytecodePatchContext.musicActivityWidgetMethodMatch by composingFirstMethod {
    instructions(79500L())
    definingClass("/MusicActivity;")
}

internal val BytecodePatchContext.musicPlaybackControlsMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Z")
    opcodes(
        Opcode.IPUT_BOOLEAN,
        Opcode.INVOKE_VIRTUAL,
        Opcode.RETURN_VOID,
    )
    definingClass("/MusicPlaybackControls;")
}

internal fun ClassDef.getNextButtonVisibilityMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.CONST_16,
        Opcode.IF_EQZ,
    )
}

internal const val OLD_ENGAGEMENT_PANEL_FEATURE_FLAG = 45427672L

internal val BytecodePatchContext.oldEngagementPanelMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    instructions(literal(OLD_ENGAGEMENT_PANEL_FEATURE_FLAG))
}

internal const val OLD_PLAYER_BACKGROUND_FEATURE_FLAG = 45415319L

/**
 * Deprecated in YouTube Music v6.34.51+
 */
internal val BytecodePatchContext.oldPlayerBackgroundMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    instructions(literal(OLD_PLAYER_BACKGROUND_FEATURE_FLAG))
}

internal const val OLD_PLAYER_LAYOUT_FEATURE_FLAG = 45399578L

/**
 * Deprecated in YouTube Music v6.31.55+
 */
internal val BytecodePatchContext.oldPlayerLayoutMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    instructions(literal(OLD_PLAYER_LAYOUT_FEATURE_FLAG))
}

internal val BytecodePatchContext.playerPatchConstructorMethodMatch by composingFirstMethod {
    returnType("V")
    definingClass(PLAYER_CLASS_DESCRIPTOR)
    name("<init>")
}

internal val BytecodePatchContext.playerViewPagerConstructorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    instructions(literal(miniPlayerViewPager))
    instructions(literal(playerViewPager))
}

internal val BytecodePatchContext.quickSeekOverlayMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes()
    instructions(literal(darkBackground))
    instructions(literal(tapBloomView))
}

internal val BytecodePatchContext.remixGenericButtonMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    opcodes(
        Opcode.CONST,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.FLOAT_TO_INT,
    )
    instructions(literal(remixGenericButtonSize))
}

internal val BytecodePatchContext.repeatTrackMethodMatch by composingFirstMethodByStrings("w_st") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "L")
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.IGET_OBJECT,
        Opcode.SGET_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.IF_NEZ,
    )
}

internal const val SHUFFLE_BUTTON_ID = 45468L

internal val BytecodePatchContext.shuffleOnClickMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/View;")
    instructions(literal(SHUFFLE_BUTTON_ID))
    name("onClick")
}

internal val BytecodePatchContext.shuffleEnumMethodMatch by composingFirstMethodByStrings(
    "SHUFFLE_OFF",
    "SHUFFLE_ALL",
    "SHUFFLE_DISABLED",
) {
    returnType("V")
    parameterTypes()
    name("<clinit>")
}

internal const val SMOOTH_TRANSITION_ANIMATION_FEATURE_FLAG = 45679250L

internal val BytecodePatchContext.smoothTransitionAnimationMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    instructions(literal(SMOOTH_TRANSITION_ANIMATION_FEATURE_FLAG))
}

internal val BytecodePatchContext.smoothTransitionAnimationInvertedParentMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("F", "F", "F", "F", "F")
    opcodes(
        Opcode.INVOKE_STATIC,
        Opcode.RETURN_VOID,
    )
}

internal val BytecodePatchContext.swipeToCloseMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    instructions(45398432L())
}

internal fun ClassDef.getSwitchToggleColorMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "J")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.CHECK_CAST,
        Opcode.IGET,
    )
}

internal val BytecodePatchContext.thickSeekBarColorMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("L")
    instructions(literal(inlineTimeBarProgressColor))
    definingClass("/MusicPlaybackControls;")
}

internal val BytecodePatchContext.thickSeekBarFeatureFlagMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    instructions(45659062L())
}

internal val BytecodePatchContext.thickSeekBarInflateMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes()
    definingClass("/MusicPlaybackControls;")
    name("onFinishInflate")
}

internal fun ClassDef.getZenModeMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "J")
    opcodes(
        Opcode.MOVE_RESULT,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT,
        Opcode.GOTO,
        Opcode.NOP,
        Opcode.SGET_OBJECT,
    )
}