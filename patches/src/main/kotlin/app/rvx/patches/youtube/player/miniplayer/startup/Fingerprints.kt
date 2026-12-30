@file:Suppress("SpellCheckingInspection")

package app.rvx.patches.youtube.player.miniplayer.startup

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.exactAccessFlags
import app.rvx.util.or
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Tested on YouTube 18.25.40 ~ 20.05.44
 *
 * This fingerprint is not compatible with YouTube 18.19.36 or earlier
 */
internal val BytecodePatchContext.showMiniplayerCommandMethodMatch by composingFirstMethod {
    // Opcode pattern looks very weak, but it's not really.
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "Ljava/util/Map;")
    opcodes(
        Opcode.IF_NEZ,
        Opcode.IF_EQZ,
    )
    instructions(121253L())
    instructions(164817L())
}