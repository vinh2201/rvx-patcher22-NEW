package app.rvx.patches.youtube.shorts.components

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.reelDynRemix
import app.rvx.patches.youtube.utils.resourceid.reelDynShare
import app.rvx.patches.youtube.utils.resourceid.reelFeedbackLike
import app.rvx.patches.youtube.utils.resourceid.reelFeedbackPause
import app.rvx.patches.youtube.utils.resourceid.reelFeedbackPlay
import app.rvx.patches.youtube.utils.resourceid.reelForcedMuteButton
import app.rvx.patches.youtube.utils.resourceid.reelPlayerFooter
import app.rvx.patches.youtube.utils.resourceid.reelRightDislikeIcon
import app.rvx.patches.youtube.utils.resourceid.reelRightLikeIcon
import app.rvx.patches.youtube.utils.resourceid.rightComment
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun ClassDef.getBottomSheetMenuDismissMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    custom {
        indexOfDismissInstruction(this) >= 0
    }
}

fun indexOfDismissInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        reference?.name == "dismiss" &&
                reference.returnType == "V" &&
                reference.parameterTypes.isEmpty()
    }

internal fun ClassDef.getBottomSheetMenuItemClickMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/widget/AdapterView;", "Landroid/view/View;", "I", "J")
    name("onItemClick")
}

internal val BytecodePatchContext.bottomSheetMenuListBuilderMethodMatch by composingFirstMethodByStrings("Bottom Sheet Menu is empty. No menu items were supported.") {
    exactAccessFlags(AccessFlags.PROTECTED, AccessFlags.FINAL)
    returnType("L")
    parameterTypes()
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.IF_EQZ,
    )
}

internal val BytecodePatchContext.liveHeaderElementsContainerMethodMatch by composingFirstMethodByStrings("Header container is null, header cannot be presented.") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/ViewGroup;", "L")
    custom {
        indexOfAddLiveHeaderElementsContainerInstruction(this) >= 0
    }
}

fun indexOfAddLiveHeaderElementsContainerInstruction(method: Method) =
    method.indexOfFirstInstruction {
        getReference<MethodReference>()?.name == "addView"
    }

internal val BytecodePatchContext.reelEnumConstructorMethodMatch by composingFirstMethodByStrings(
    "REEL_LOOP_BEHAVIOR_UNKNOWN",
    "REEL_LOOP_BEHAVIOR_SINGLE_PLAY",
    "REEL_LOOP_BEHAVIOR_REPEAT",
    "REEL_LOOP_BEHAVIOR_END_SCREEN",
) {
    returnType("V")
}

internal fun ClassDef.getReelEnumStaticMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("L")
    parameterTypes("I")
}

/**
 * YouTube 18.49.36 ~
 */
internal val BytecodePatchContext.reelPlaybackRepeatMethodMatch by composingFirstMethodByStrings("YoutubePlayerState is in throwing an Error.") {
    returnType("V")
    parameterTypes("L")
}

internal fun ClassDef.getReelPlaybackMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("J")
    custom {
        indexOfMilliSecondsInstruction(this) >= 0 &&
                indexOfInitializationInstruction(this) >= 0
    }
}

private fun indexOfMilliSecondsInstruction(method: Method) =
    method.indexOfFirstInstruction {
        getReference<FieldReference>()?.name == "MILLISECONDS"
    }

internal fun indexOfInitializationInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_DIRECT &&
                reference?.name == "<init>" &&
                reference.parameterTypes.size == 3 &&
                reference.parameterTypes.firstOrNull() == "I"
    }

internal const val SHORTS_HUD_FEATURE_FLAG = 45644023L

/**
 * Fix [HUD is hidden](https://github.com/ReVanced/revanced-patches/issues/4426)
 */
internal val BytecodePatchContext.shortsHUDFeatureMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes()
    instructions(literal(SHORTS_HUD_FEATURE_FLAG))
}

internal val BytecodePatchContext.reelFeedbackMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(reelFeedbackLike))
    instructions(literal(reelFeedbackPause))
    instructions(literal(reelFeedbackPlay))
}

internal val BytecodePatchContext.shortsButtonMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(reelDynRemix))
    instructions(literal(reelDynShare))
    instructions(literal(reelRightDislikeIcon))
    instructions(literal(reelRightLikeIcon))
    instructions(literal(rightComment))
}

internal val BytecodePatchContext.shortsPausedHeaderMethodMatch by composingFirstMethodByStrings("r_pfcv") {
    returnType("Landroid/view/View;")
    opcodes(
        Opcode.IF_NEZ,
        Opcode.IGET_OBJECT,
        Opcode.CONST,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
    )
}

internal val BytecodePatchContext.shortsPivotLegacyMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Z", "Z", "L")
    instructions(literal(reelForcedMuteButton))
}

internal fun ClassDef.getShortsSubscriptionsTabletMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "L", "Z")
    opcodes(
        Opcode.INVOKE_STATIC,
        Opcode.IGET,
        Opcode.IF_EQZ,
    )
}

internal val BytecodePatchContext.shortsSubscriptionsTabletParentMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    instructions(literal(reelPlayerFooter))
}

// Used to show timestamps in Shorts.
internal const val TIME_STAMP_PRIMARY_FEATURE_FLAG = 45627350L
internal const val TIME_STAMP_SECONDARY_FEATURE_FLAG = 45638282L
internal const val TIME_STAMP_TERTIARY_FEATURE_FLAG = 45638187L
internal const val TIME_STAMP_QUATERNARY_FEATURE_FLAG = 45643039L

// Used to make Shorts played on a channel show timestamp.
internal const val TIME_STAMP_RELATIVE_INDEX_LITERAL = 10002L

// If this feature flag is not disabled, clear mode will be forcibly enabled after passing to the previous Shorts.
internal const val TIME_STAMP_CLEAR_DISPLAY_FEATURE_FLAG = 45649743L

// Prerequisites: Enable Shorts timestamp.
internal const val CLEAR_MODE_FEATURE_FLAG = 45643040L

internal val BytecodePatchContext.shortsTimeStampPrimarySecondaryMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("I")
    parameterTypes("I")
    instructions(literal(TIME_STAMP_PRIMARY_FEATURE_FLAG))
    instructions(literal(TIME_STAMP_SECONDARY_FEATURE_FLAG))
    instructions(literal(TIME_STAMP_RELATIVE_INDEX_LITERAL))
}

internal val BytecodePatchContext.shortsTimeStampTertiaryMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(literal(TIME_STAMP_TERTIARY_FEATURE_FLAG))
}

internal val BytecodePatchContext.shortsTimeStampQuaternaryMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(literal(TIME_STAMP_QUATERNARY_FEATURE_FLAG))
}

internal val BytecodePatchContext.shortsTimeStampClearDisplayMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(literal(TIME_STAMP_CLEAR_DISPLAY_FEATURE_FLAG))
}

internal val BytecodePatchContext.shortsClearModeMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(literal(CLEAR_MODE_FEATURE_FLAG))
}

internal val BytecodePatchContext.shortsToolBarMethodMatch by composingFirstMethodByStrings("Null topBarButtons") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    opcodes(
        Opcode.IPUT_BOOLEAN,
    )
    custom {
        parameterTypes.firstOrNull() == "Z"
    }
}

internal const val FULLSCREEN_FEATURE_FLAG = 45398938L

internal val BytecodePatchContext.shortsFullscreenFeatureMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(literal(FULLSCREEN_FEATURE_FLAG))
}

internal const val SHORTS_EXPERIMENTAL_PLAYER_FEATURE_FLAG = 45677719L

internal val BytecodePatchContext.shortsExperimentalPlayerFeatureFlagMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(literal(SHORTS_EXPERIMENTAL_PLAYER_FEATURE_FLAG))
}

internal const val RENDER_NEXT_UI_FEATURE_FLAG = 45649743L

internal val BytecodePatchContext.renderNextUIFeatureFlagMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(literal(RENDER_NEXT_UI_FEATURE_FLAG))
}
