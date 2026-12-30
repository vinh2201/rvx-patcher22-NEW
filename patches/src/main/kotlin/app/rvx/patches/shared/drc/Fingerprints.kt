package app.rvx.patches.shared.drc

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef

/**
 * YouTube 19.30 ~
 * YouTube Music 7.13 ~
 */
internal fun ClassDef.getCompressionRatioMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Lj${'$'}/util/Optional;")
    parameterTypes()
    opcodes(
        Opcode.IF_EQZ,
        Opcode.IGET,
        Opcode.NEG_FLOAT,
    )
}

/**
 * ~ YouTube 19.29
 * ~ YouTube Music 7.12
 */
internal fun ClassDef.getCompressionRatioLegacyMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("F")
    parameterTypes()
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.IGET,
        Opcode.RETURN,
    )
}

internal const val VOLUME_NORMALIZATION_EXPERIMENTAL_FEATURE_FLAG = 45425391L

internal val BytecodePatchContext.volumeNormalizationConfigMethodMatch by composingFirstMethod {
    instructions(literal(VOLUME_NORMALIZATION_EXPERIMENTAL_FEATURE_FLAG))
}
