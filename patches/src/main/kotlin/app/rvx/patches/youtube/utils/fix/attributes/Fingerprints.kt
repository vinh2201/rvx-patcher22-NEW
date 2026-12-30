package app.rvx.patches.youtube.utils.fix.attributes

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.ytOutlineMoonZ
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Tested on YouTube 19.25.xx ~ YouTube 20.02.xx.
 */
internal val BytecodePatchContext.setSleepTimerDrawableMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Z", "Ljava/lang/String;")
    opcodes(
        Opcode.INVOKE_VIRTUAL, // Context.getResources()
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.CONST, // R.drawable.yt_outline_moon_z_vd_theme_24
        Opcode.INVOKE_VIRTUAL, // Resources.getDrawable(int)
    )
    instructions(literal(ytOutlineMoonZ))
}

internal const val STATS_FOR_NERDS_FEATURE_FLAG = 45673427L

internal val BytecodePatchContext.statsForNerdsFeatureFlagMethodMatch by composingFirstMethod {
    returnType("Z")
    instructions(literal(STATS_FOR_NERDS_FEATURE_FLAG))
}
