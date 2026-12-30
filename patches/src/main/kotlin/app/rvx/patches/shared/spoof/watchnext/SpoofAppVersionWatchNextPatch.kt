package app.rvx.patches.shared.spoof.watchnext

import app.rvx.util.indexOfMatchedString
import app.revanced.com.android.tools.smali.dexlib2.mutable.MutableMethod
import app.revanced.com.android.tools.smali.dexlib2.mutable.MutableMethod.Companion.toMutable
import app.revanced.patcher.custom
import app.revanced.patcher.extensions.addInstruction
import app.revanced.patcher.extensions.addInstructionsWithLabels
import app.revanced.patcher.extensions.getInstruction
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchBuilder
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.patch.PatchException
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patcher.returnType
import app.rvx.patches.shared.clientTypeMethodMatch
import app.rvx.patches.shared.createPlayerRequestBodyMethodMatch
import app.rvx.patches.shared.indexOfClientInfoInstruction
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import app.rvx.util.indexOfFirstInstructionOrThrow
import app.rvx.util.indexOfFirstInstructionReversed
import app.rvx.util.indexOfFirstInstructionReversedOrThrow
import app.rvx.util.or
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

fun spoofAppVersionWatchNextPatch(
    block: BytecodePatchBuilder.() -> Unit = {},
    patchRequired: BytecodePatchBuilder.() -> Boolean = { false },
    availabilityDescriptor: String,
    appVersionDescriptor: String,
    executeBlock: BytecodePatchContext.() -> Unit = {},
) = bytecodePatch(
    description = "spoofAppVersionWatchNextPatch",
) {
    block()

    apply {
        if (patchRequired()) {
            fun MutableMethod.getReference(index: Int) =
                getInstruction<ReferenceInstruction>(index).reference

            fun MutableMethod.getFieldReference(index: Int) =
                getReference(index) as FieldReference

            val (clientInfoClass, clientInfoReference, clientVersionReference) =
                clientTypeMethodMatch.let {
                    with(it.method) {
                        val clientInfoIndex = indexOfClientInfoInstruction(this)
                        val dummyClientVersionIndex = it.method.indexOfMatchedString("10.29")
                        val dummyClientVersionRegister =
                            getInstruction<OneRegisterInstruction>(dummyClientVersionIndex).registerA
                        val clientVersionIndex =
                            indexOfFirstInstructionOrThrow(dummyClientVersionIndex) {
                                opcode == Opcode.IPUT_OBJECT &&
                                        getReference<FieldReference>()?.type == "Ljava/lang/String;" &&
                                        (this as TwoRegisterInstruction).registerA == dummyClientVersionRegister
                            }

                        val clientInfoReference = getFieldReference(clientInfoIndex)
                        val clientInfoClass = clientInfoReference.definingClass

                        Triple(
                            clientInfoClass,
                            clientInfoReference,
                            getFieldReference(clientVersionIndex)
                        )
                    }
                }

            fun getSmaliInstructions(isStatic: Boolean): String {
                val clientInfoParameter = if (isStatic) "p0" else "p1"
                return """
                    invoke-static { }, $availabilityDescriptor
                    move-result v0
                    if-eqz v0, :disabled
                    invoke-static { }, $appVersionDescriptor
                    move-result-object v0
                    iget-object v1, $clientInfoParameter, $clientInfoReference
                    iput-object v0, v1, $clientVersionReference
                    :disabled
                    return-void
                    """
            }

            // region patch for spoof client body for the '/get_watch' endpoint.

            createPlayerRequestBodyMethodMatch.let {
                it.method.apply {
                    val helperMethodName = "setClientInfo"
                    val checkCastIndex = it[0]

                    val checkCastInstruction =
                        getInstruction<OneRegisterInstruction>(checkCastIndex)
                    val requestMessageInstanceRegister = checkCastInstruction.registerA
                    val clientInfoContainerClassName =
                        checkCastInstruction.getReference<TypeReference>()!!.type

                    addInstruction(
                        checkCastIndex + 1,
                        "invoke-static { v$requestMessageInstanceRegister }, " +
                                "$definingClass->$helperMethodName($clientInfoContainerClassName)V",
                    )

                    // Change client info to use the spoofed values.
                    // Do this in a helper method, to remove the need of picking out multiple free registers from the hooked code.
                    it.classDef.methods.add(
                        ImmutableMethod(
                            definingClass,
                            helperMethodName,
                            listOf(
                                ImmutableMethodParameter(
                                    clientInfoContainerClassName,
                                    annotations,
                                    "clientInfoContainer"
                                )
                            ),
                            "V",
                            AccessFlags.PRIVATE or AccessFlags.STATIC,
                            annotations,
                            null,
                            MutableMethodImplementation(4),
                        ).toMutable().apply {
                            addInstructionsWithLabels(
                                0,
                                getSmaliInstructions(true),
                            )
                        },
                    )
                }
            }

            // endregion.

            // region patch for spoof client body for the '/next' endpoint.

            val watchNextResponseModelClass =
                with(watchNextResponseModelClassResolverMethodMatch.method) {
                    val listenableFutureIndex =
                        indexOfListenableFutureReference(this)
                    val watchNextResponseModelClassIndex =
                        indexOfFirstInstructionOrThrow(listenableFutureIndex, Opcode.CHECK_CAST)

                    getReference(watchNextResponseModelClassIndex).toString()
                }

            val watchNextSyntheticMethodMatch = firstMethodComposite {
                returnType("Ljava/lang/Object;")
                parameterTypes("Lcom/google/protobuf/MessageLite;")
                opcodes(
                    Opcode.CHECK_CAST,
                    Opcode.NEW_INSTANCE,
                    Opcode.INVOKE_DIRECT,
                    Opcode.RETURN_OBJECT,
                )
                custom {
                    val classDef = immutableClassDef
                    val method = this
                    if (classDef.methods.count() != 2) return@custom false
                    val methodAccessFlags = method.accessFlags
                    // 'public final bridge synthetic' or 'public final synthetic'
                    if (!AccessFlags.SYNTHETIC.isSet(methodAccessFlags)) return@custom false
                    if (!AccessFlags.FINAL.isSet(methodAccessFlags)) return@custom false
                    if (!AccessFlags.PUBLIC.isSet(methodAccessFlags)) return@custom false

                    method.indexOfFirstInstructionReversed {
                        val reference = getReference<MethodReference>()
                        opcode == Opcode.INVOKE_DIRECT &&
                                reference?.definingClass == watchNextResponseModelClass &&
                                reference.returnType == "V" &&
                                reference.name == "<init>" &&
                                reference.parameterTypes.size == 1
                    } >= 0
                }
            }

            val syntheticClass = watchNextSyntheticMethodMatch.immutableClassDef
                .getWatchNextConstructorMethodMatch().let { result ->
                with(result.method) {
                    val directIndex = result[0]
                    val startRegister =
                        getInstruction<RegisterRangeInstruction>(directIndex).startRegister
                    val directReference =
                        getReference(directIndex) as MethodReference
                    val messageIndex =
                        directReference.parameterTypes.indexOfFirst { it == "Lcom/google/protobuf/MessageLite;" }
                    val targetRegister = startRegister + messageIndex + 1 + 2

                    val targetIndex = indexOfFirstInstructionReversedOrThrow(directIndex) {
                        (opcode == Opcode.SGET_OBJECT || opcode == Opcode.NEW_INSTANCE) &&
                                (this as OneRegisterInstruction).registerA == targetRegister
                    }
                    val targetReference = getReference(targetIndex)

                    val syntheticClass = when (targetReference) {
                        is FieldReference -> {
                            targetReference.type
                        }

                        is TypeReference -> {
                            targetReference.type
                        }

                        else -> {
                            throw PatchException("synthetic class not found.")
                        }
                    }
                    syntheticClass
                }
            }

            fun indexOfClientMessageInstruction(method: Method) =
                method.indexOfFirstInstruction {
                    val reference = getReference<FieldReference>()
                    opcode == Opcode.IPUT_OBJECT &&
                            reference?.type == clientInfoClass &&
                            reference.name == "d"
                }

            val clientMessageMethodMatch = firstMethodComposite {
                exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
                returnType("Ljava/lang/Object;")
                custom {
                    immutableClassDef.type == syntheticClass &&
                            indexOfClientMessageInstruction(this) >= 0
                }
            }

            clientMessageMethodMatch.let {
                it.method.apply {
                    val helperMethodName = "patch_setClientVersion"

                    val insertIndex = indexOfClientMessageInstruction(this)
                    val messageRegister =
                        getInstruction<TwoRegisterInstruction>(insertIndex).registerA

                    addInstruction(
                        insertIndex,
                        "invoke-direct { p0, v$messageRegister }, $definingClass->$helperMethodName($clientInfoClass)V"
                    )

                    it.classDef.methods.add(
                        ImmutableMethod(
                            definingClass,
                            helperMethodName,
                            listOf(
                                ImmutableMethodParameter(
                                    clientInfoClass,
                                    annotations,
                                    "clientInfoClass"
                                )
                            ),
                            "V",
                            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                            annotations,
                            null,
                            MutableMethodImplementation(4),
                        ).toMutable().apply {
                            addInstructionsWithLabels(
                                0,
                                getSmaliInstructions(false),
                            )
                        },
                    )
                }
            }

            // endregion.

        }

        executeBlock()
    }
}
