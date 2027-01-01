package app.rvx.patches.youtube.video.information

import com.android.tools.smali.dexlib2.util.MethodUtil
import app.revanced.patcher.firstMethod
import app.revanced.patcher.firstClassDef
import app.rvx.util.methodCall
import app.revanced.patcher.CompositeMatch
import app.rvx.util.indexOfMatchedString
import app.revanced.com.android.tools.smali.dexlib2.mutable.MutableClassDef
import app.revanced.com.android.tools.smali.dexlib2.mutable.MutableMethod
import app.revanced.com.android.tools.smali.dexlib2.mutable.MutableMethod.Companion.toMutable
import app.revanced.patcher.extensions.ExternalLabel
import app.revanced.patcher.extensions.addInstruction
import app.revanced.patcher.extensions.addInstructions
import app.revanced.patcher.extensions.addInstructionsWithLabels
import app.revanced.patcher.extensions.getInstruction
import app.revanced.patcher.extensions.removeInstruction
import app.revanced.patcher.extensions.toInstructions
import app.revanced.patcher.patch.PatchException
import app.revanced.patcher.patch.bytecodePatch
import app.rvx.patches.shared.FIXED_RESOLUTION_STRING
import app.rvx.patches.shared.formatStreamModelToStringMethodMatch
import app.rvx.patches.shared.getPlaybackStartParametersConstructorMethodMatch
import app.rvx.patches.shared.mdxPlayerDirectorSetVideoStageMethodMatch
import app.rvx.patches.shared.playbackStartParametersToStringMethodMatch
import app.rvx.patches.shared.videoLengthMethodMatch
import app.rvx.patches.youtube.utils.PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR
import app.rvx.patches.youtube.utils.YOUTUBE_FORMAT_STREAM_MODEL_CLASS_TYPE
import app.rvx.patches.youtube.utils.YOUTUBE_VIDEO_QUALITY_CLASS_TYPE
import app.rvx.patches.youtube.utils.extension.Constants.SHARED_PATH
import app.rvx.patches.youtube.utils.extension.Constants.VIDEO_PATH
import app.rvx.patches.youtube.utils.playertype.playerTypeHookPatch
import app.rvx.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.rvx.patches.youtube.utils.videoEndMethodMatch
import app.rvx.patches.youtube.utils.videoIdShortsMethodMatch
import app.rvx.patches.youtube.video.playerresponse.Hook
import app.rvx.patches.youtube.video.playerresponse.addPlayerResponseMethodHook
import app.rvx.patches.youtube.video.playerresponse.playerResponseMethodHookPatch
import app.rvx.patches.youtube.video.videoid.hookPlayerResponseVideoId
import app.rvx.patches.youtube.video.videoid.hookVideoId
import app.rvx.patches.youtube.video.videoid.videoIdPatch
import app.rvx.util.addInstructionsAtControlFlowLabel
import app.rvx.util.addStaticFieldToExtension
import app.rvx.util.cloneMutable
import app.rvx.util.findFieldFromToString
import app.rvx.util.findMethodFromToString
import app.rvx.util.getReference
import app.rvx.util.getWalkerMethod
import app.rvx.util.indexOfFirstInstructionOrThrow
import app.rvx.util.indexOfFirstInstructionReversedOrThrow
import app.rvx.util.indexOfFirstLiteralInstructionOrThrow
import app.rvx.util.or
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION_CLASS_DESCRIPTOR =
    "$SHARED_PATH/VideoInformation;"

private const val EXTENSION_VIDEO_QUALITY_CLASS_DESCRIPTOR =
    "$VIDEO_PATH/VideoQualityPatch;"

private const val EXTENSION_VIDEO_QUALITY_MENU_INTERFACE =
    "$VIDEO_PATH/VideoQualityPatch\$VideoQualityMenuInterface;"

private const val REGISTER_PLAYER_RESPONSE_MODEL = 8

private const val REGISTER_CHANNEL_ID = 0
private const val REGISTER_CHANNEL_NAME = 1
private const val REGISTER_VIDEO_ID = 2
private const val REGISTER_VIDEO_TITLE = 3
private const val REGISTER_VIDEO_LENGTH = 4

@Suppress("unused")
private const val REGISTER_VIDEO_LENGTH_DUMMY = 5
private const val REGISTER_VIDEO_IS_LIVE = 6

private lateinit var channelIdMethodCall: String
private lateinit var channelNameMethodCall: String
private lateinit var videoIdMethodCall: String
private lateinit var videoTitleMethodCall: String
private lateinit var videoLengthMethodCall: String
private lateinit var videoIsLiveMethodCall: String

private lateinit var videoInformationMethod: MutableMethod
private lateinit var backgroundVideoInformationMethod: MutableMethod
private lateinit var shortsVideoInformationMethod: MutableMethod

/**
 * Used in [videoEndMethodMatch] and [mdxPlayerDirectorSetVideoStageMethodMatch].
 * Since both classes are inherited from the same class,
 * [videoEndMethodMatch] and [mdxPlayerDirectorSetVideoStageMethodMatch] always have the same [seekSourceEnumType] and [seekSourceMethodName].
 */
private var seekSourceEnumType = ""
private var seekSourceMethodName = ""
private var seekRelativeSourceMethodName = ""
private var cloneSeekRelativeSourceMethod = false

private lateinit var playerConstructorMethod: MutableMethod
private var playerConstructorInsertIndex = -1

private lateinit var mdxConstructorMethod: MutableMethod
private var mdxConstructorInsertIndex = -1

private lateinit var videoTimeConstructorMethod: MutableMethod
private var videoTimeConstructorInsertIndex = 2

private lateinit var setPlaybackSpeedMethodReference: MethodReference

// Used by other patches.
internal lateinit var speedSelectionInsertMethod: MutableMethod
internal lateinit var videoEndMethod: MutableMethod

val videoInformationPatch = bytecodePatch(
    description = "videoInformationPatch",
) {
    dependsOn(
        playerResponseMethodHookPatch,
        playerTypeHookPatch,
        sharedResourceIdPatch,
        videoIdPatch
    )

    apply {
        fun cloneSeekRelativeSourceMethod(mutableClass: MutableClassDef) {
            if (!cloneSeekRelativeSourceMethod) return

            val methods = mutableClass.methods

            methods.find { method ->
                method.name == seekRelativeSourceMethodName
            }?.apply {
                methods.add(
                    cloneMutable(
                        returnType = "Z"
                    ).apply {
                        val lastIndex = implementation!!.instructions.lastIndex

                        removeInstruction(lastIndex)
                        addInstructions(
                            lastIndex, """
                            move-result p1
                            return p1
                            """
                        )
                    }
                )
            }
        }

        fun addSeekInterfaceMethods(
            targetClass: MutableClassDef,
            targetMethod: MutableMethod,
            seekMethodName: String,
            methodName: String,
            fieldMethodName: String,
            fieldName: String
        ) {
            targetMethod.apply {
                targetClass.methods.add(
                    ImmutableMethod(
                        definingClass,
                        fieldMethodName,
                        listOf(ImmutableMethodParameter("J", annotations, "time")),
                        "Z",
                        AccessFlags.PUBLIC or AccessFlags.FINAL,
                        annotations,
                        null,
                        ImmutableMethodImplementation(
                            4, """
                                # first enum (field a) is SEEK_SOURCE_UNKNOWN
                                sget-object v0, $seekSourceEnumType->a:$seekSourceEnumType
                                invoke-virtual {p0, p1, p2, v0}, $definingClass->$seekMethodName(J$seekSourceEnumType)Z
                                move-result p1
                                return p1
                                """.toInstructions(),
                            null,
                            null
                        )
                    ).toMutable()
                )

                val smaliInstructions =
                    """
                        if-eqz v0, :ignore
                        invoke-virtual {v0, p0, p1}, $definingClass->$fieldMethodName(J)Z
                        move-result v0
                        return v0
                        :ignore
                        const/4 v0, 0x0
                        return v0
                        """

                addStaticFieldToExtension(
                    EXTENSION_CLASS_DESCRIPTOR,
                    methodName,
                    fieldName,
                    definingClass,
                    smaliInstructions
                )
            }
        }

        fun CompositeMatch.getPlayerResponseInstruction(
            returnType: String,
            matchedString: String? = null
        ): String {
            method.apply {
                val startIndex = if (matchedString != null)
                    indexOfMatchedString(matchedString)
                else
                    0
                val targetReference = getInstruction<ReferenceInstruction>(
                    indexOfFirstInstructionOrThrow(startIndex) {
                        val reference = getReference<MethodReference>()
                        (opcode == Opcode.INVOKE_INTERFACE_RANGE || opcode == Opcode.INVOKE_INTERFACE) &&
                                reference?.definingClass == PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR &&
                                reference.returnType == returnType
                    }
                ).reference

                return "invoke-interface {v$REGISTER_PLAYER_RESPONSE_MODEL}, $targetReference"
            }
        }

        videoEndMethodMatch.method.apply {
            firstClassDef(definingClass).firstMethod { MethodUtil.isConstructor(this) }.let {
                playerConstructorMethod = it
                playerConstructorInsertIndex = it.indexOfFirstInstructionOrThrow {
                    opcode == Opcode.INVOKE_DIRECT && getReference<MethodReference>()?.name == "<init>"
                } + 1
            }

            // hook the player controller for use through extension
            onCreateHook(EXTENSION_CLASS_DESCRIPTOR, "initialize")

            seekSourceEnumType = parameterTypes[1].toString()
            seekSourceMethodName = name

            videoEndMethodMatch.immutableClassDef
                .getSeekRelativeMethodMatch().method.also { method ->
                seekRelativeSourceMethodName = method.name
                cloneSeekRelativeSourceMethod = method.returnType == "V"
            }

            cloneSeekRelativeSourceMethod(videoEndMethodMatch.classDef)

            // Create extension interface methods.
            addSeekInterfaceMethods(
                videoEndMethodMatch.classDef,
                this,
                seekSourceMethodName,
                "overrideVideoTime",
                "seekTo",
                "videoInformationClass"
            )
            // The added methods are declared in the class of this method, so they must be added to that class.
            addSeekInterfaceMethods(
                videoEndMethodMatch.classDef,
                this,
                seekRelativeSourceMethodName,
                "overrideVideoTimeRelative",
                "seekToRelative",
                "videoInformationClass"
            )

            val literalIndex = indexOfFirstLiteralInstructionOrThrow(45368273L)
            val walkerIndex = indexOfFirstInstructionReversedOrThrow(literalIndex) {
                val reference = getReference<MethodReference>()
                (opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        reference?.definingClass == definingClass &&
                        reference.parameterTypes.isEmpty() &&
                        reference.returnType == "V"
            }

            videoEndMethod = getWalkerMethod(walkerIndex)
        }

        mdxPlayerDirectorSetVideoStageMethodMatch.method.apply {
            firstClassDef(definingClass).firstMethod { MethodUtil.isConstructor(this) }.let {
                mdxConstructorMethod = it
                mdxConstructorInsertIndex = it.indexOfFirstInstructionOrThrow {
                    opcode == Opcode.INVOKE_DIRECT && getReference<MethodReference>()?.name == "<init>"
                } + 1
            }

            // hook the MDX director for use through extension
            onCreateHookMdx(EXTENSION_CLASS_DESCRIPTOR, "initializeMdx")

            cloneSeekRelativeSourceMethod(mdxPlayerDirectorSetVideoStageMethodMatch.classDef)

            // Create extension interface methods.
            addSeekInterfaceMethods(
                mdxPlayerDirectorSetVideoStageMethodMatch.classDef,
                this,
                seekSourceMethodName,
                "overrideMDXVideoTime",
                "seekTo",
                "videoInformationMDXClass"
            )
            addSeekInterfaceMethods(
                mdxPlayerDirectorSetVideoStageMethodMatch.classDef,
                this,
                seekRelativeSourceMethodName,
                "overrideMDXVideoTimeRelative",
                "seekToRelative",
                "videoInformationMDXClass"
            )
        }

        /**
         * Set current video information
         */
        channelIdMethodCall =
            channelIdMethodMatch.getPlayerResponseInstruction("Ljava/lang/String;")
        channelNameMethodCall =
            channelNameMethodMatch.getPlayerResponseInstruction(
                        "Ljava/lang/String;",
                        "setMetadata may only be called once"
                    )
        videoIdMethodCall = videoIdMethodMatch.getPlayerResponseInstruction("Ljava/lang/String;")
        videoTitleMethodCall =
            videoTitleMethodMatch.getPlayerResponseInstruction("Ljava/lang/String;")
        videoLengthMethodCall = videoLengthMethodMatch.getPlayerResponseInstruction("J")
        videoIsLiveMethodCall = channelIdMethodMatch.getPlayerResponseInstruction("Z")

        playbackInitializationMethodMatch.let {
            it.method.apply {
                val targetIndex = indexOfPlayerResponseModelDirectInstruction(this) + 1
                val targetRegister = getInstruction<OneRegisterInstruction>(targetIndex).registerA

                addInstruction(
                    targetIndex + 1,
                    "invoke-direct {p0, v$targetRegister}, $definingClass->setVideoInformation($PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR)V"
                )

                videoInformationMethod = getVideoInformationMethod()
                it.classDef.methods.add(videoInformationMethod)

                hookVideoInformation("$EXTENSION_CLASS_DESCRIPTOR->setVideoInformation(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JZ)V")
            }
        }

        videoIdBackgroundPlayMethodMatch.let {
            it.method.apply {
                val targetIndex = indexOfPlayerResponseModelInterfaceInstruction(this)
                val targetRegister = getInstruction<FiveRegisterInstruction>(targetIndex).registerC

                addInstruction(
                    targetIndex,
                    "invoke-direct {p0, v$targetRegister}, $definingClass->setVideoInformation($PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR)V"
                )

                backgroundVideoInformationMethod = getVideoInformationMethod()
                it.classDef.methods.add(backgroundVideoInformationMethod)
            }
        }

        videoIdShortsMethodMatch.let {
            it.method.apply {
                val targetIndex = indexOfPlayerResponseModelInterfaceInstruction(this)
                val targetRegister = getInstruction<FiveRegisterInstruction>(targetIndex).registerC

                addInstruction(
                    targetIndex,
                    "invoke-direct {p0, v$targetRegister}, $definingClass->setVideoInformation($PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR)V"
                )

                shortsVideoInformationMethod = getVideoInformationMethod()
                it.classDef.methods.add(shortsVideoInformationMethod)
            }
        }

        /**
         * Set current video time method
         */
        playerControllerSetTimeReferenceMethodMatch.let {
            videoTimeConstructorMethod =
                it.getWalkerMethod(it[0])
        }

        /**
         * Set current video time
         */
        videoTimeHook(EXTENSION_CLASS_DESCRIPTOR, "setVideoTime")

        /**
         * Set current video id
         */
        hookVideoId("$EXTENSION_CLASS_DESCRIPTOR->setVideoId(Ljava/lang/String;)V")
        hookPlayerResponseVideoId(
            "$EXTENSION_CLASS_DESCRIPTOR->setPlayerResponseVideoId(Ljava/lang/String;Z)V"
        )
        // Call before any other video id hooks,
        // so they can use VideoInformation and check if the video id is for a Short.
        addPlayerResponseMethodHook(
            Hook.PlayerParameterBeforeVideoId(
                "$EXTENSION_CLASS_DESCRIPTOR->newPlayerResponseParameter(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/String;"
            )
        )

        /**
         * Hook current playback speed
         */
        onPlaybackSpeedItemClickMethodMatch.let {
            it.method.apply {
                speedSelectionInsertMethod = this
                val speedSelectionValueInstructionIndex =
                    indexOfFirstInstructionOrThrow(Opcode.IGET)

                val setPlaybackSpeedContainerClassFieldIndex =
                    indexOfFirstInstructionReversedOrThrow(
                        speedSelectionValueInstructionIndex,
                        Opcode.IGET_OBJECT
                    )
                val setPlaybackSpeedContainerClassFieldReference =
                    getInstruction<ReferenceInstruction>(setPlaybackSpeedContainerClassFieldIndex).reference

                val setPlaybackSpeedClassFieldReference =
                    getInstruction<ReferenceInstruction>(speedSelectionValueInstructionIndex + 1).reference

                setPlaybackSpeedMethodReference =
                    getInstruction<ReferenceInstruction>(speedSelectionValueInstructionIndex + 2).reference as MethodReference

                // add override playback speed method
                it.classDef.methods.add(
                    ImmutableMethod(
                        definingClass,
                        "overridePlaybackSpeed",
                        listOf(ImmutableMethodParameter("F", annotations, null)),
                        "V",
                        AccessFlags.PUBLIC or AccessFlags.PUBLIC,
                        annotations,
                        null,
                        ImmutableMethodImplementation(
                            4, """
                                # Check if the playback speed is not auto (-2.0f)
                                const/4 v0, 0x0
                                cmpg-float v0, v3, v0
                                if-lez v0, :ignore
                                
                                # Get the container class field.
                                iget-object v0, v2, $setPlaybackSpeedContainerClassFieldReference  

                                # For some reason, in YouTube 19.44.39 this value is sometimes null.
                                if-eqz v0, :ignore

                                # Get the field from its class.
                                iget-object v1, v0, $setPlaybackSpeedClassFieldReference
                                
                                # Invoke setPlaybackSpeed on that class.
                                invoke-virtual {v1, v3}, $setPlaybackSpeedMethodReference

                                :ignore
                                return-void
                                """.toInstructions(), null, null
                        )
                    ).toMutable()
                )

                // set current playback speed
                val walkerMethod = getWalkerMethod(speedSelectionValueInstructionIndex + 2)
                walkerMethod.apply {
                    addInstruction(
                        this.implementation!!.instructions.size - 1,
                        "invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->setPlaybackSpeed(F)V"
                    )
                }
            }
        }

        videoIdShortsMethodMatch.let {
            it.method.apply {
                val shortsPlaybackSpeedClassField = it.classDef.fields.find { field ->
                    field.type == setPlaybackSpeedMethodReference.definingClass
                } ?: throw PatchException("Failed to find hook field")

                val smaliInstructions =
                    """
                        if-eqz v0, :ignore
                        invoke-virtual {v0, p0}, $definingClass->overridePlaybackSpeed(F)V
                        :ignore
                        return-void
                        """

                addStaticFieldToExtension(
                    EXTENSION_CLASS_DESCRIPTOR,
                    "overridePlaybackSpeed",
                    "playbackSpeedShortsClass",
                    definingClass,
                    smaliInstructions
                )

                // add override playback speed method
                it.classDef.methods.add(
                    ImmutableMethod(
                        definingClass,
                        "overridePlaybackSpeed",
                        listOf(ImmutableMethodParameter("F", annotations, null)),
                        "V",
                        AccessFlags.PUBLIC or AccessFlags.PUBLIC,
                        annotations,
                        null,
                        ImmutableMethodImplementation(
                            3, """
                                # Check if the playback speed is not auto (-2.0f)
                                const/4 v0, 0x0
                                cmpg-float v0, v2, v0
                                if-lez v0, :ignore
                                
                                # Get the container class field.
                                iget-object v0, v1, $shortsPlaybackSpeedClassField  

                                # For some reason, in YouTube 19.44.39 this value is sometimes null.
                                if-eqz v0, :ignore
                                
                                # Invoke setPlaybackSpeed on that class.
                                invoke-virtual {v0, v2}, $setPlaybackSpeedMethodReference

                                :ignore
                                return-void
                                """.toInstructions(), null, null
                        )
                    ).toMutable()
                )
            }
        }

        playbackSpeedClassMethodMatch.method.apply {
            val index = indexOfFirstInstructionOrThrow(Opcode.RETURN_OBJECT)
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            val playbackSpeedClass = this.returnType

            // set playback speed class
            addInstructionsAtControlFlowLabel(
                index,
                "sput-object v$register, $EXTENSION_CLASS_DESCRIPTOR->playbackSpeedClass:$playbackSpeedClass"
            )

            val smaliInstructions =
                """
                    if-eqz v0, :ignore
                    invoke-virtual {v0, p0}, $playbackSpeedClass->overridePlaybackSpeed(F)V
                    return-void
                    :ignore
                    nop
                    """

            addStaticFieldToExtension(
                EXTENSION_CLASS_DESCRIPTOR,
                "overridePlaybackSpeed",
                "playbackSpeedClass",
                playbackSpeedClass,
                smaliInstructions,
                false
            ).apply {
                val jumpIndex = indexOfFirstInstructionOrThrow(Opcode.NOP)

                addInstructionsWithLabels(
                    0, """
                        invoke-static {}, $EXTENSION_CLASS_DESCRIPTOR->isPlayerInitialized()Z
                        move-result v0
                        if-eqz v0, :ignore
                        """, ExternalLabel("ignore", getInstruction(jumpIndex))
                )
            }

            hookBackgroundPlayVideoInformation("$EXTENSION_CLASS_DESCRIPTOR->newVideoStarted(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JZ)V")
        }

        /**
         * Hook current video quality
         */
        onCreateHook(EXTENSION_VIDEO_QUALITY_CLASS_DESCRIPTOR, "newVideoStarted")

        videoQualityMethodMatch.let {
            // Fix bad data used by YouTube.
            val (qualityNameField, resolutionField) = with(it.method) {
                val qualityNameIndex = indexOfVideoQualityNameFieldInstruction(this)
                val resolutionIndex = indexOfVideoQualityResolutionFieldInstruction(this)
                val qualityNameReference =
                    getInstruction<ReferenceInstruction>(qualityNameIndex).reference
                val resolutionReference =
                    getInstruction<ReferenceInstruction>(resolutionIndex).reference
                val qualityNameRegister =
                    getInstruction<TwoRegisterInstruction>(qualityNameIndex).registerA
                val resolutionRegister =
                    getInstruction<TwoRegisterInstruction>(resolutionIndex).registerA

                addInstructions(
                    0, """
                        invoke-static { v$qualityNameRegister, v$resolutionRegister }, $EXTENSION_VIDEO_QUALITY_CLASS_DESCRIPTOR->fixVideoQualityResolution(Ljava/lang/String;I)I
                        move-result v$resolutionRegister
                        """
                )

                Pair(
                    qualityNameReference,
                    resolutionReference
                )
            }

            // Add methods to access obfuscated quality fields.
            it.classDef.apply {
                methods.add(
                    ImmutableMethod(
                        type,
                        "patch_getQualityName",
                        listOf(),
                        "Ljava/lang/String;",
                        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                        null,
                        null,
                        MutableMethodImplementation(2),
                    ).toMutable().apply {
                        addInstructions(
                            0, """
                                iget-object v0, p0, $qualityNameField
                                return-object v0
                                """
                        )
                    }
                )

                methods.add(
                    ImmutableMethod(
                        type,
                        "patch_getResolution",
                        listOf(),
                        "I",
                        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                        null,
                        null,
                        MutableMethodImplementation(2),
                    ).toMutable().apply {
                        addInstructions(
                            0, """
                                iget v0, p0, $resolutionField
                                return v0
                                """
                        )
                    }
                )
            }
        }

        val formatStreamFpsReference = formatStreamingModelQualityLabelBuilderMethodMatch
            .let {
                with(it.method) {
                    val stringIndex = it.method.indexOfMatchedString("60")
                    val formatStreamIndex = indexOfFirstInstructionReversedOrThrow(stringIndex) {
                        val reference = getReference<MethodReference>()
                        opcode == Opcode.INVOKE_VIRTUAL &&
                                reference?.definingClass == YOUTUBE_FORMAT_STREAM_MODEL_CLASS_TYPE &&
                                reference.parameterTypes.isEmpty() &&
                                reference.returnType == "I"
                    }
                    getInstruction<ReferenceInstruction>(formatStreamIndex).reference
                }
            }

        val formatStreamQualityNameReference = formatStreamingModelQualityLabelBuilderMethodMatch.method
            .methodCall()

        val formatStreamITagReference =
            formatStreamModelToStringMethodMatch.immutableMethod
                .findMethodFromToString("FormatStream(itag=")
                .methodCall()

        val formatStreamResolutionReference =
            formatStreamModelBuilderMethodMatch.immutableClassDef
                .getAvailableVideoFormatsMethodMatch().let {
                with(it.method) {
                    val formatStreamIndex = it[0] + 1
                    val formatStreamResolutionReference =
                        getInstruction<ReferenceInstruction>(formatStreamIndex).reference as MethodReference

                    addInstructions(
                        0,
                        "invoke-static { p0 }, $EXTENSION_VIDEO_QUALITY_CLASS_DESCRIPTOR->setVideoFormat(Ljava/util/List;)V"
                    )

                    formatStreamResolutionReference
                }
            }

        mapOf(
            formatStreamFpsReference to "patch_getFps",
            formatStreamITagReference to "patch_getITag",
            formatStreamResolutionReference to "patch_getResolution",
            formatStreamQualityNameReference to "patch_getQualityName"
        ).forEach { (reference, methodName) ->
            val returnTypeIsInteger = reference.toString().endsWith("I")
            val returnType = if (returnTypeIsInteger) "I" else "Ljava/lang/String;"
            val smaliInstructions = if (returnTypeIsInteger)
                """
                    invoke-virtual { p0 }, $reference
                    move-result v0
                    return v0
                """
            else
                """
                    invoke-virtual { p0 }, $reference
                    move-result-object v0
                    return-object v0
                """
            firstClassDef(YOUTUBE_FORMAT_STREAM_MODEL_CLASS_TYPE)
                .methods.add(
                    ImmutableMethod(
                        YOUTUBE_FORMAT_STREAM_MODEL_CLASS_TYPE,
                        methodName,
                        listOf(),
                        returnType,
                        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                        null,
                        null,
                        MutableMethodImplementation(2),
                    ).toMutable().apply {
                        addInstructions(
                            0,
                            smaliInstructions
                        )
                    }
                )
        }

        initFormatStreamParentMethodMatch.immutableClassDef
            .getInitFormatStreamMethodMatch().method
            .apply {
                val preferredFormatStreamIndex =
                    indexOfPreferredFormatStreamInstruction(this)
                val preferredFormatStreamReference =
                    getInstruction<ReferenceInstruction>(preferredFormatStreamIndex).reference
                val preferredFormatStreamInstruction =
                    getInstruction<TwoRegisterInstruction>(preferredFormatStreamIndex)
                val preferredFormatStreamRegister =
                    preferredFormatStreamInstruction.registerA
                val definingClassRegister =
                    preferredFormatStreamInstruction.registerB

                addInstructions(
                    preferredFormatStreamIndex + 1, """
                        invoke-static { v$preferredFormatStreamRegister }, $EXTENSION_VIDEO_QUALITY_CLASS_DESCRIPTOR->getVideoFormat($YOUTUBE_FORMAT_STREAM_MODEL_CLASS_TYPE)$YOUTUBE_FORMAT_STREAM_MODEL_CLASS_TYPE
                        move-result-object v$preferredFormatStreamRegister
                        iput-object v$preferredFormatStreamRegister, v$definingClassRegister, $preferredFormatStreamReference
                        """
                )
            }

        val initialResolutionField =
            playbackStartParametersToStringMethodMatch.immutableMethod
                .findFieldFromToString(FIXED_RESOLUTION_STRING)

        playbackStartParametersToStringMethodMatch.immutableClassDef
            .getPlaybackStartParametersConstructorMethodMatch().method
            .apply {
                val index = indexOfFirstInstructionReversedOrThrow {
                    opcode == Opcode.IPUT_OBJECT &&
                            getReference<FieldReference>() == initialResolutionField
                }
                val register = getInstruction<TwoRegisterInstruction>(index).registerA

                addInstructions(
                    index, """
                        invoke-static {v$register}, $EXTENSION_VIDEO_QUALITY_CLASS_DESCRIPTOR->getInitialVideoQuality(Lj${'$'}/util/Optional;)Lj${'$'}/util/Optional;
                        move-result-object v$register
                        """
                )
            }

        formatStreamModelBuilderMethodMatch.immutableClassDef
            .getVideoQualityArrayMethodMatch().let {
            it.method.apply {
                val index = it[0]
                val register = getInstruction<OneRegisterInstruction>(index).registerA

                addInstructionsAtControlFlowLabel(
                    index, """
                        invoke-static { v$register }, $EXTENSION_VIDEO_QUALITY_CLASS_DESCRIPTOR->removeLowFpsVideoQualities(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$register
                        """
                )
            }
        }

        videoQualityListMethodMatch.let {
            val classDef = it.classDef
            it.method.apply {
                classDef.interfaces.add(EXTENSION_VIDEO_QUALITY_MENU_INTERFACE)

                classDef.methods.add(
                    ImmutableMethod(
                        definingClass,
                        "patch_setQuality",
                        listOf(
                            ImmutableMethodParameter(
                                YOUTUBE_VIDEO_QUALITY_CLASS_TYPE,
                                annotations,
                                null
                            )
                        ),
                        "V",
                        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                        null,
                        null,
                        MutableMethodImplementation(2),
                    ).toMutable().apply {
                        val setQualityMenuIndexMethod = classDef.methods.single { method ->
                            method.parameterTypes.firstOrNull() == YOUTUBE_VIDEO_QUALITY_CLASS_TYPE
                        }

                        addInstructions(
                            0,
                            """
                                invoke-virtual { p0, p1 }, $setQualityMenuIndexMethod
                                return-void
                                """
                        )
                    }
                )
                val interfaceIndex = it[0]
                val listRegister =
                    getInstruction<FiveRegisterInstruction>(interfaceIndex).registerD
                val indexRegister =
                    getInstruction<FiveRegisterInstruction>(interfaceIndex).registerE

                addInstructions(
                    interfaceIndex, """
                        invoke-static { v$listRegister, p0, v$indexRegister }, $EXTENSION_VIDEO_QUALITY_CLASS_DESCRIPTOR->setVideoQuality([$YOUTUBE_VIDEO_QUALITY_CLASS_TYPE${EXTENSION_VIDEO_QUALITY_MENU_INTERFACE}I)I
                        move-result v$indexRegister
                        """
                )
            }
        }

        videoQualitySetterMethodMatch.let {
            it.method.apply {
                val textIndex = it[-1]
                val textRegister = getInstruction<TwoRegisterInstruction>(textIndex).registerA

                addInstruction(
                    textIndex + 1,
                    "invoke-static {v$textRegister}, $EXTENSION_VIDEO_QUALITY_CLASS_DESCRIPTOR->updateQualityString(Ljava/lang/String;)V"
                )
            }
        }
    }
}

private fun MutableMethod.getVideoInformationMethod(): MutableMethod =
    ImmutableMethod(
        definingClass,
        "setVideoInformation",
        listOf(
            ImmutableMethodParameter(
                PLAYER_RESPONSE_MODEL_CLASS_DESCRIPTOR,
                annotations,
                null
            )
        ),
        "V",
        AccessFlags.PRIVATE or AccessFlags.FINAL,
        annotations,
        null,
        ImmutableMethodImplementation(
            REGISTER_PLAYER_RESPONSE_MODEL + 1, """
                $channelIdMethodCall
                move-result-object v$REGISTER_CHANNEL_ID
                $channelNameMethodCall
                move-result-object v$REGISTER_CHANNEL_NAME
                $videoIdMethodCall
                move-result-object v$REGISTER_VIDEO_ID
                $videoTitleMethodCall
                move-result-object v$REGISTER_VIDEO_TITLE
                $videoLengthMethodCall
                move-result-wide v$REGISTER_VIDEO_LENGTH
                $videoIsLiveMethodCall
                move-result v$REGISTER_VIDEO_IS_LIVE
                return-void
                """.toInstructions(),
            null,
            null
        )
    ).toMutable()

private fun MutableMethod.insert(insertIndex: Int, register: String, descriptor: String) =
    addInstruction(insertIndex, "invoke-static/range { $register }, $descriptor")

/**
 * Hook the player controller.  Called when a video is opened or the current video is changed.
 *
 * Note: This hook is called very early and is called before the video id, video time, video length,
 * and many other data fields are set.
 *
 * @param targetMethodClass The descriptor for the class to invoke when the player controller is created.
 * @param targetMethodName The name of the static method to invoke when the player controller is created.
 */
internal fun onCreateHook(targetMethodClass: String, targetMethodName: String) =
    playerConstructorMethod.addInstruction(
        playerConstructorInsertIndex++,
        "invoke-static { }, $targetMethodClass->$targetMethodName()V"
    )

/**
 * Hook the MDX player director. Called when playing videos while casting to a big screen device.
 *
 * @param targetMethodClass The descriptor for the class to invoke when the player controller is created.
 * @param targetMethodName The name of the static method to invoke when the player controller is created.
 */
internal fun onCreateHookMdx(targetMethodClass: String, targetMethodName: String) =
    mdxConstructorMethod.addInstruction(
        mdxConstructorInsertIndex++,
        "invoke-static { }, $targetMethodClass->$targetMethodName()V"
    )

/**
 * Hook the video time.
 * The hook is usually called once per second.
 *
 * @param targetMethodClass The descriptor for the static method to invoke when the player controller is created.
 * @param targetMethodName The name of the static method to invoke when the player controller is created.
 */
internal fun videoTimeHook(targetMethodClass: String, targetMethodName: String) =
    videoTimeConstructorMethod.addInstruction(
        videoTimeConstructorInsertIndex++,
        "invoke-static { p1, p2 }, $targetMethodClass->$targetMethodName(J)V"
    )

/**
 * This method is invoked on both regular videos and Shorts.
 */
internal fun hookVideoInformation(descriptor: String) =
    videoInformationMethod.apply {
        val index = implementation!!.instructions.lastIndex

        insert(
            index,
            "v$REGISTER_CHANNEL_ID .. v$REGISTER_VIDEO_IS_LIVE",
            descriptor
        )
    }

/**
 * This method is invoked only in regular videos.
 */
internal fun hookBackgroundPlayVideoInformation(descriptor: String) =
    backgroundVideoInformationMethod.apply {
        val index = implementation!!.instructions.lastIndex

        insert(
            index,
            "v$REGISTER_CHANNEL_ID .. v$REGISTER_VIDEO_IS_LIVE",
            descriptor
        )
    }

/**
 * This method is invoked only in shorts videos.
 */
internal fun hookShortsVideoInformation(descriptor: String) =
    shortsVideoInformationMethod.apply {
        val index = implementation!!.instructions.lastIndex

        insert(
            index,
            "v$REGISTER_CHANNEL_ID .. v$REGISTER_VIDEO_IS_LIVE",
            descriptor
        )
    }