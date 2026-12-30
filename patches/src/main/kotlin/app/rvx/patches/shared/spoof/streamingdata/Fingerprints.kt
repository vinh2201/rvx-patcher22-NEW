package app.rvx.patches.shared.spoof.streamingdata

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// In YouTube 17.34.36, this class is obfuscated.
const val STREAMING_DATA_OUTER_CLASS =
    "Lcom/google/protos/youtube/api/innertube/StreamingDataOuterClass${'$'}StreamingData;"

internal val BytecodePatchContext.buildInitPlaybackRequestMethodMatch by composingFirstMethodByStrings(
    "Content-Type",
    "Range",
) {
    returnType("Lorg/chromium/net/UrlRequest\$Builder;")
    opcodes(
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IGET_OBJECT, // Moves the request URI string to a register to build the request with.
    )
    custom {
        indexOfUriToStringInstruction(this) >= 0
    }
}

internal val BytecodePatchContext.buildMediaDataSourceMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    parameterTypes(
        "Landroid/net/Uri;",
        "J",
        "I",
        "[B",
        "Ljava/util/Map;",
        "J",
        "J",
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/Object;",
    )
}

internal val BytecodePatchContext.buildPlayerRequestURIMethodMatch by composingFirstMethodByStrings(
    "key",
    "asig",
) {
    returnType("Ljava/lang/String;")
    custom {
        indexOfUriToStringInstruction(this) >= 0
    }
}

internal fun indexOfUriToStringInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>().toString() == "Landroid/net/Uri;->toString()Ljava/lang/String;"
    }

internal fun ClassDef.getCreateStreamingDataMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.IPUT_OBJECT,
        Opcode.IGET_OBJECT,
        Opcode.IF_NEZ,
        Opcode.SGET_OBJECT,
        Opcode.IPUT_OBJECT,
    )
}

internal val BytecodePatchContext.createStreamingDataParentMethodMatch by composingFirstMethodByStrings("Invalid playback type; streaming data is not playable") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes()
}

internal val BytecodePatchContext.getEmptyRegistryMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Lcom/google/protobuf/ExtensionRegistryLite;")
    parameterTypes()
    definingClass("Lcom/google/protobuf/ExtensionRegistryLite;")
    custom {
        name != "getGeneratedRegistry"
    }
}

internal val BytecodePatchContext.protobufClassParseByteBufferMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PROTECTED, AccessFlags.STATIC)
    returnType("L")
    parameterTypes("L", "Ljava/nio/ByteBuffer;")
    opcodes(
        Opcode.SGET_OBJECT,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.RETURN_OBJECT,
    )
    name("parseFrom")
}

internal val BytecodePatchContext.nerdsStatsFormatBuilderMethodMatch by composingFirstMethodByStrings("codecs=\"") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Ljava/lang/String;")
    parameterTypes("L")
}

internal fun ClassDef.getVideoStreamingDataConstructorMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    custom {
        indexOfGetAdaptiveFormatsFieldInstruction(this) >= 0
    }
}

internal fun indexOfGetAdaptiveFormatsFieldInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<FieldReference>()
        opcode == Opcode.IGET_OBJECT &&
                reference?.definingClass == STREAMING_DATA_OUTER_CLASS &&
                // Field f: 'adaptiveFormats'.
                // Field name is always 'f', regardless of the client version.
                reference.name == "f" &&
                reference.type.startsWith("L")
    }

/**
 * On YouTube, this class is 'Lcom/google/android/libraries/youtube/innertube/model/media/VideoStreamingData;'
 * On YouTube Music, class names are obfuscated.
 */
internal val BytecodePatchContext.videoStreamingDataToStringMethodMatch by composingFirstMethodByStrings("VideoStreamingData(itags=") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Ljava/lang/String;")
    parameterTypes()
    name("toString")
}

internal const val DISABLED_BY_SABR_STREAMING_URI_STRING = "DISABLED_BY_SABR_STREAMING_URI"

internal val BytecodePatchContext.mediaFetchEnumConstructorMethodMatch by composingFirstMethodByStrings(
    "ENABLED",
    "DISABLED_FOR_PLAYBACK",
    DISABLED_BY_SABR_STREAMING_URI_STRING,
) {
    returnType("V")
}

internal const val HLS_CURRENT_TIME_FEATURE_FLAG = 45355374L

internal val BytecodePatchContext.hlsCurrentTimeMethodMatch by composingFirstMethod {
    parameterTypes("Z", "L")
    instructions(literal(HLS_CURRENT_TIME_FEATURE_FLAG))
}

// Feature flag that turns on Platypus programming language code compiled to native C++.
// This code appears to replace the player config after the streams are loaded.
// Flag is present in YouTube 19.34, but is missing Platypus stream replacement code until 19.43.
// Flag and Platypus code is also present in newer versions of YouTube Music.
internal const val MEDIA_FETCH_HOT_CONFIG_FEATURE_FLAG = 45645570L

internal val BytecodePatchContext.mediaFetchHotConfigMethodMatch by composingFirstMethod {
    instructions(literal(MEDIA_FETCH_HOT_CONFIG_FEATURE_FLAG))
}

// YouTube 20.10 ~ / YouTube Music 8.12 ~
internal const val MEDIA_FETCH_HOT_CONFIG_ALTERNATIVE_FEATURE_FLAG = 45683169L

internal val BytecodePatchContext.mediaFetchHotConfigAlternativeMethodMatch by composingFirstMethod {
    instructions(literal(MEDIA_FETCH_HOT_CONFIG_ALTERNATIVE_FEATURE_FLAG))
}

// Feature flag that enables different code for parsing and starting video playback,
// but it's exact purpose is not known. If this flag is enabled while stream spoofing
// then videos will never start playback and load forever.
// Flag does not seem to affect playback if spoofing is off.
// YouTube 19.50 ~ / YouTube Music 7.33 ~
internal const val PLAYBACK_START_CHECK_ENDPOINT_USED_FEATURE_FLAG = 45665455L

internal val BytecodePatchContext.playbackStartDescriptorFeatureFlagMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes()
    instructions(literal(PLAYBACK_START_CHECK_ENDPOINT_USED_FEATURE_FLAG))
}

internal fun ClassDef.getProgressBarVisibilityMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    custom {
        indexOfProgressBarVisibilityInstruction(this) >= 0
    }
}

internal fun indexOfProgressBarVisibilityInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.toString() == "Landroid/widget/ProgressBar;->setVisibility(I)V"
    }

internal val BytecodePatchContext.progressBarVisibilityParentMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    instructions(literal(playerLoadingViewThin))
}
