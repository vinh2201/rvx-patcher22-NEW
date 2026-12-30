package app.rvx.patches.music.utils.returnyoutubedislike

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.music.utils.resourceid.buttonIconPaddingMedium
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.textComponentMethodMatch by composingFirstMethod {
    returnType("V")
    opcodes(
        Opcode.CONST_HIGH16,
    )
    instructions(literal(buttonIconPaddingMedium))
}
