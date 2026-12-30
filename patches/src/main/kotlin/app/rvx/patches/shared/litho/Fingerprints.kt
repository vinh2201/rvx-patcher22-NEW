package app.rvx.patches.shared.litho

import app.revanced.patcher.after
import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instruction
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.containsLiteralInstruction
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val BUFFER_UPD_FEATURE_FLAG = 45419603L

internal val BytecodePatchContext.bufferUpbFeatureFlagMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("L")
    parameterTypes("L")
    instructions(literal(BUFFER_UPD_FEATURE_FLAG))
}

internal val BytecodePatchContext.byteBufferMethodMatch by composingFirstMethod {
    // Check method count and field count to support both YouTube and YouTube Music
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("I", "Ljava/nio/ByteBuffer;")
    instructions(
        instruction(),
        after(Opcode.IF_EQZ()),
        after(Opcode.IPUT()),
        after(Opcode.INVOKE_VIRTUAL()),
        after(Opcode.MOVE_RESULT()),
        after(Opcode.SUB_INT_2ADDR()),
        after(Opcode.IPUT()),
        after(Opcode.IGET_OBJECT()),
        after(Opcode.INVOKE_VIRTUAL()),
        after(Opcode.MOVE_RESULT()),
        after(Opcode.IPUT()),
        after(Opcode.RETURN_VOID()),
        after(Opcode.CONST_4()),
        after(Opcode.IPUT()),
        after(Opcode.IPUT()),
        after(Opcode.GOTO()),
    )
    custom {
        immutableClassDef.methods.count() > 6
                && immutableClassDef.fields.count() > 4
    }
}

internal val BytecodePatchContext.emptyComponentMethodMatch by composingFirstMethodByStrings("EmptyComponent") {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.CONSTRUCTOR)
    parameterTypes()
    custom {
        val classDef = immutableClassDef
        classDef.methods.filter { AccessFlags.STATIC.isSet(it.accessFlags) }.size == 1
    }
}

internal val BytecodePatchContext.componentContextParserMethodMatch by composingFirstMethodByStrings("Number of bits must be positive")

internal val BytecodePatchContext.componentContextParserLegacyMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    opcodes(
        Opcode.INVOKE_INTERFACE,
        Opcode.INVOKE_STATIC_RANGE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IGET_OBJECT,
    )
    custom {
        val method = this
        method.indexOfFirstInstruction {
            opcode == Opcode.CONST_STRING &&
                    getReference<StringReference>()
                        ?.string.toString()
                        .startsWith("Error while converting")
        } >= 0
    }
}

internal val BytecodePatchContext.componentCreateMethodMatch by composingFirstMethodByStrings(
    "Element missing correct type extension",
    "Element missing type",
)

internal val BytecodePatchContext.lithoThreadExecutorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    parameterTypes("I", "I", "I")
    custom {
        immutableClassDef.superclass == "Ljava/util/concurrent/ThreadPoolExecutor;" &&
                containsLiteralInstruction(1L) // 1L = default thread timeout.
    }
}

/**
 * Since YouTube v19.18.41 and YT Music 7.01.53, pathBuilder is being handled by a different Method.
 */
internal val BytecodePatchContext.componentContextSubParserMethodMatch by composingFirstMethodByStrings("Number of bits must be positive") {
    returnType("L")
}

internal const val PATH_UPD_FEATURE_FLAG = 45631264L

internal val BytecodePatchContext.pathUpbFeatureFlagMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes()
    instructions(literal(PATH_UPD_FEATURE_FLAG))
}