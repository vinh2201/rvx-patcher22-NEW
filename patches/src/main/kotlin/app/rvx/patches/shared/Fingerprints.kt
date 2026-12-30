package app.rvx.patches.shared

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.shared.extension.Constants.EXTENSION_SETTING_CLASS_DESCRIPTOR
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
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val ANDROID_AUTOMOTIVE_STRING = "Android Automotive"
internal const val CLIENT_INFO_CLASS_DESCRIPTOR =
    "Lcom/google/protos/youtube/api/innertube/InnertubeContext\$ClientInfo;"

internal val BytecodePatchContext.authenticationChangeListenerMethodMatch by composingFirstMethodByStrings("Authentication changed while request was being made") {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    custom {
        indexOfMessageLiteBuilderReference(this) >= 0
    }
}

internal fun indexOfMessageLiteBuilderReference(method: Method, type: String = "L") =
    method.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_VIRTUAL &&
                reference?.parameterTypes?.isEmpty() == true &&
                reference.returnType.startsWith(type)
    }

internal val BytecodePatchContext.autoMotiveMethodMatch by composingFirstMethodByStrings(ANDROID_AUTOMOTIVE_STRING) {
    opcodes(
        Opcode.GOTO,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT,
        Opcode.IF_EQZ,
    )
    custom {
        !immutableClassDef.type.startsWith("Lapp/")
    }
}

internal val BytecodePatchContext.buildRequestParentMethodMatch by composingFirstMethodByStrings("If-Modified-Since") {
    returnType("Ljava/util/Map;")
}

internal fun ClassDef.getBuildRequestMethodMatch() = firstMethodComposite {
    custom {
        implementation != null &&
                indexOfNewUrlRequestBuilderInstruction(this) >= 0 &&
                // Earlier targets
                (indexOfEntrySetInstruction(this) >= 0 ||
                        // Later targets
                        parameters[1].type == "Ljava/util/Map;")
    }
}

internal fun indexOfNewUrlRequestBuilderInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>().toString() == "Lorg/chromium/net/CronetEngine;->newUrlRequestBuilder(Ljava/lang/String;Lorg/chromium/net/UrlRequest${'$'}Callback;Ljava/util/concurrent/Executor;)Lorg/chromium/net/UrlRequest${'$'}Builder;"
    }

internal fun indexOfEntrySetInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_INTERFACE &&
                getReference<MethodReference>().toString() == "Ljava/util/Map;->entrySet()Ljava/util/Set;"
    }

internal val BytecodePatchContext.clientParameterMethodMatch by composingFirstMethodByStrings(
    "cplatform",
    "c",
    "cver",
    "cos",
    "cosver",
    "csdk",
    "cbr",
    "cbrver",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
}

internal val BytecodePatchContext.clientTypeMethodMatch by composingFirstMethodByStrings("10.29") {
    opcodes(
        Opcode.IGET,
        Opcode.IPUT, // Sets ClientInfo.clientId.
    )
    custom {
        indexOfClientInfoInstruction(this) >= 0
    }
}

fun indexOfClientInfoInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.IPUT_OBJECT &&
                getReference<FieldReference>()?.type == CLIENT_INFO_CLASS_DESCRIPTOR
    }

internal val BytecodePatchContext.conversionContextToStringMethodMatch by composingFirstMethodByStrings(
    // YTM 6.20: "ConversionContext{container="
    // Others:   "ConversionContext{containerInternal="
    "ConversionContext{container",
    ", identifierProperty=",
) {
    parameterTypes()
    name("toString")
}

internal val BytecodePatchContext.createPlayerRequestBodyWithModelMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes()
    opcodes(
        Opcode.OR_INT_LIT16,
    )
    custom {
        indexOfBrandInstruction(this) >= 0 &&
                indexOfManufacturerInstruction(this) >= 0 &&
                indexOfModelInstruction(this) >= 0 &&
                indexOfReleaseInstruction(this) >= 0 &&
                indexOfSdkInstruction(this) >= 0
    }
}

fun indexOfBrandInstruction(method: Method) =
    method.indexOfFieldReference("Landroid/os/Build;->BRAND:Ljava/lang/String;")

fun indexOfManufacturerInstruction(method: Method) =
    method.indexOfFieldReference("Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;")

fun indexOfModelInstruction(method: Method) =
    method.indexOfFieldReference("Landroid/os/Build;->MODEL:Ljava/lang/String;")

fun indexOfReleaseInstruction(method: Method) =
    method.indexOfFieldReference("Landroid/os/Build${'$'}VERSION;->RELEASE:Ljava/lang/String;")

fun indexOfSdkInstruction(method: Method) =
    method.indexOfFieldReference("Landroid/os/Build${'$'}VERSION;->SDK_INT:I")

private fun Method.indexOfFieldReference(string: String) = indexOfFirstInstruction {
    val reference = getReference<FieldReference>() ?: return@indexOfFirstInstruction false

    reference.toString() == string
}

internal val BytecodePatchContext.createPlayerRequestBodyMethodMatch by composingFirstMethodByStrings("ms") {
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.CHECK_CAST,
        Opcode.IGET,
        Opcode.AND_INT_LIT16,
    )
}

/**
 * On YouTube, this class is 'Lcom/google/android/libraries/youtube/innertube/model/media/FormatStreamModel;'
 * On YouTube Music, class names are obfuscated.
 */
internal val BytecodePatchContext.formatStreamModelConstructorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    opcodes(
        Opcode.IGET_WIDE,
        Opcode.IPUT_WIDE,
    )
    instructions(45374643L())
}

internal const val IS_DEFAULT_AUDIO_TRACK_STRING =
    "isDefaultAudioTrack="
internal const val AUDIO_TRACK_DISPLAY_NAME_STRING =
    "audioTrackDisplayName="
internal const val AUDIO_TRACK_ID_STRING =
    "audioTrackId="

/**
 * On YouTube, this class is 'Lcom/google/android/libraries/youtube/innertube/model/media/FormatStreamModel;'
 * On YouTube Music, class names are obfuscated.
 */
internal val BytecodePatchContext.formatStreamModelToStringMethodMatch by composingFirstMethodByStrings(
    IS_DEFAULT_AUDIO_TRACK_STRING,
    AUDIO_TRACK_DISPLAY_NAME_STRING,
    AUDIO_TRACK_ID_STRING,
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Ljava/lang/String;")
    name("toString")
}

internal val BytecodePatchContext.mdxPlayerDirectorSetVideoStageMethodMatch by composingFirstMethodByStrings("MdxDirector setVideoStage ad should be null when videoStage is not an Ad state ")

internal val BytecodePatchContext.sharedSettingMethodMatch by composingFirstMethod {
    returnType("V")
    definingClass(EXTENSION_SETTING_CLASS_DESCRIPTOR)
    name("<clinit>")
}

internal val BytecodePatchContext.spannableStringBuilderMethodMatch by composingFirstMethod {
    returnType("Ljava/lang/CharSequence;")
    custom {
        val method = this
        method.indexOfFirstInstruction {
            opcode == Opcode.CONST_STRING &&
                    getReference<StringReference>()
                        ?.string.toString()
                        .startsWith("Failed to set PB Style Run Extension in TextComponentSpec.")
        } >= 0 &&
                indexOfSpannableStringInstruction(method) >= 0
    }
}

const val SPANNABLE_STRING_REFERENCE =
    "Landroid/text/SpannableString;->valueOf(Ljava/lang/CharSequence;)Landroid/text/SpannableString;"

fun indexOfSpannableStringInstruction(method: Method) = method.indexOfFirstInstruction {
    opcode == Opcode.INVOKE_STATIC &&
            getReference<MethodReference>()?.toString() == SPANNABLE_STRING_REFERENCE
}

internal val BytecodePatchContext.startVideoInformerMethodMatch by composingFirstMethodByStrings("pc") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    opcodes(
        Opcode.INVOKE_INTERFACE,
        Opcode.RETURN_VOID,
    )
    custom {
        val method = this
        method.implementation
            ?.instructions
            ?.withIndex()
            ?.filter { (_, instruction) ->
                instruction.opcode == Opcode.CONST_STRING
            }
            ?.map { (index, _) -> index }
            ?.size == 1
    }
}

internal val BytecodePatchContext.videoLengthMethodMatch by composingFirstMethodByStrings("Gaplessly transitioning away from an Ad before it ends.") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
}

internal val BytecodePatchContext.dislikeMethodMatch by composingFirstMethodByStrings("like/dislike") {
    returnType("V")
}

internal val BytecodePatchContext.likeMethodMatch by composingFirstMethodByStrings("like/like") {
    returnType("V")
}

internal val BytecodePatchContext.removeLikeMethodMatch by composingFirstMethodByStrings("like/removelike") {
    returnType("V")
}

internal fun ClassDef.getPlaybackStartParametersConstructorMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    opcodes(
        Opcode.IPUT_OBJECT,
    )
}

internal const val FIXED_RESOLUTION_STRING = ", initialPlaybackVideoQualityFixedResolution="
internal const val WATCH_NEXT_RESPONSE_PROCESSING_DELAY_STRING =
    ", watchNextResponseProcessingDelay="

internal val BytecodePatchContext.playbackStartParametersToStringMethodMatch by composingFirstMethodByStrings(
    FIXED_RESOLUTION_STRING,
    WATCH_NEXT_RESPONSE_PROCESSING_DELAY_STRING,
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Ljava/lang/String;")
    name("toString")
}