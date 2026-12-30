package app.rvx.patches.youtube.video.information

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR
import app.rvx.patches.youtube.utils.YOUTUBE_FORMAT_STREAM_MODEL_CLASS_TYPE
import app.rvx.patches.youtube.utils.YOUTUBE_VIDEO_QUALITY_CLASS_TYPE
import app.rvx.patches.youtube.utils.resourceid.notificationBigPictureIconWidth
import app.rvx.patches.youtube.utils.resourceid.qualityAuto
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

internal val BytecodePatchContext.channelIdMethodMatch by composingFirstMethodByStrings("com.google.android.apps.youtube.mdx.watch.LAST_MEALBAR_PROMOTED_LIVE_FEED_CHANNELS") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Ljava/lang/Object;")
}

internal val BytecodePatchContext.channelNameMethodMatch by composingFirstMethodByStrings(
    "setMetadata may only be called once",
    "Person",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
}

internal val BytecodePatchContext.onPlaybackSpeedItemClickMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/widget/AdapterView;", "Landroid/view/View;", "I", "J")
    name("onItemClick")
    custom {
        val method = this
        method.indexOfFirstInstruction {
                    opcode == Opcode.IGET_OBJECT &&
                            getReference<FieldReference>()?.type == PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR
                } >= 0
    }
}

internal val BytecodePatchContext.playbackInitializationMethodMatch by composingFirstMethodByStrings("play() called when the player wasn\'t loaded.") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    custom {
        indexOfPlayerResponseModelDirectInstruction(this) >= 0
    }
}

internal fun indexOfPlayerResponseModelDirectInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_DIRECT &&
                getReference<MethodReference>()?.returnType == PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR
    }

internal val BytecodePatchContext.playbackSpeedClassMethodMatch by composingFirstMethodByStrings("PLAYBACK_RATE_MENU_BOTTOM_SHEET_FRAGMENT") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("L")
    parameterTypes("L")
    opcodes(
        Opcode.RETURN_OBJECT,
    )
}

internal val BytecodePatchContext.playerControllerSetTimeReferenceMethodMatch by composingFirstMethodByStrings("Media progress reported outside media playback: ") {
    opcodes(
        Opcode.INVOKE_DIRECT_RANGE,
        Opcode.IGET_OBJECT,
    )
}

internal val BytecodePatchContext.seekRelativeMethodMatch by composingFirstMethod {
    // returnType = "Z", ~ YouTube 19.39.39
    // returnType = "V", YouTube 19.40.xx ~
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    parameterTypes("J", "L")
    opcodes(
        Opcode.ADD_LONG_2ADDR,
        Opcode.INVOKE_VIRTUAL,
    )
}

internal fun ClassDef.getSeekRelativeMethodMatch() = firstMethodComposite {
    // returnType = "Z", ~ YouTube 19.39.39
    // returnType = "V", YouTube 19.40.xx ~
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    parameterTypes("J", "L")
    opcodes(
        Opcode.ADD_LONG_2ADDR,
        Opcode.INVOKE_VIRTUAL,
    )
}

internal val BytecodePatchContext.videoIdMethodMatch by composingFirstMethodByStrings("Failed to download video (IllegalStateException): %s") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
}

/**
 * Renamed from VideoIdWithoutShortsFingerprint
 */
internal val BytecodePatchContext.videoIdBackgroundPlayMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.IF_EQZ,
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IPUT_OBJECT,
        Opcode.MONITOR_EXIT,
        Opcode.RETURN_VOID,
        Opcode.MONITOR_EXIT,
        Opcode.RETURN_VOID,
    )
    name("l")
    custom {
        immutableClassDef.methods.count() == 17 &&
                implementation != null &&
                indexOfPlayerResponseModelInterfaceInstruction(this) >= 0
    }
}

fun indexOfPlayerResponseModelInterfaceInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_INTERFACE &&
                getReference<MethodReference>()?.definingClass == PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR
    }

internal val BytecodePatchContext.videoTitleMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    instructions(literal(notificationBigPictureIconWidth))
}

internal val BytecodePatchContext.videoQualityMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    opcodes(
        Opcode.IPUT_BOOLEAN,
        Opcode.IPUT_OBJECT,
        Opcode.RETURN_VOID,
    )
    definingClass(YOUTUBE_VIDEO_QUALITY_CLASS_TYPE)
    custom {
        parameterTypes.size > 3 &&
                indexOfVideoQualityNameFieldInstruction(this) >= 0 &&
                indexOfVideoQualityResolutionFieldInstruction(this) >= 0
    }
}

fun indexOfVideoQualityNameFieldInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<FieldReference>()
        opcode == Opcode.IPUT_OBJECT &&
                reference?.type == "Ljava/lang/String;" &&
                reference.definingClass == YOUTUBE_VIDEO_QUALITY_CLASS_TYPE
    }

fun indexOfVideoQualityResolutionFieldInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<FieldReference>()
        opcode == Opcode.IPUT &&
                reference?.type == "I" &&
                reference.definingClass == YOUTUBE_VIDEO_QUALITY_CLASS_TYPE
    }

internal val BytecodePatchContext.videoQualitySetterMethodMatch by composingFirstMethodByStrings("menu_item_video_quality") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("[L", "I", "Z")
    opcodes(
        Opcode.IF_GE,
        Opcode.AGET_OBJECT,
        Opcode.IGET_OBJECT,
    )
}

internal val BytecodePatchContext.videoQualityListMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.INVOKE_INTERFACE,
        Opcode.RETURN_VOID,
    )
    instructions(literal(qualityAuto))
}

internal fun ClassDef.getAvailableVideoFormatsMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.STATIC)
    returnType("V")
    parameterTypes("Ljava/util/List;", "I")
    opcodes(
        Opcode.CHECK_CAST,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
    )
}

internal val BytecodePatchContext.formatStreamModelBuilderMethodMatch by composingFirstMethodByStrings("vprng") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
}

internal val BytecodePatchContext.formatStreamingModelQualityLabelBuilderMethodMatch by composingFirstMethodByStrings("60") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Ljava/lang/String;")
    parameterTypes()
}

internal val BytecodePatchContext.initFormatStreamParentMethodMatch by composingFirstMethodByStrings("noopytm") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
}

internal fun ClassDef.getInitFormatStreamMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    custom {
        indexOfPreferredFormatStreamInstruction(this) >= 0
    }
}

internal fun indexOfPreferredFormatStreamInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.IGET_OBJECT &&
                getReference<FieldReference>()?.type == YOUTUBE_FORMAT_STREAM_MODEL_CLASS_TYPE
    }

internal fun ClassDef.getVideoQualityArrayMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.STATIC, AccessFlags.FINAL)
    returnType("Ljava/util/List;")
    parameterTypes("Ljava/util/List;", "L")
    opcodes(
        Opcode.RETURN_OBJECT,
    )
}
