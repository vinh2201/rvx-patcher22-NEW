package app.rvx.patches.music.misc.backgroundplayback

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.definingClass
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.backgroundPlaybackManagerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Z")
    parameterTypes("L")
    instructions(64657230L())
}

internal val BytecodePatchContext.dataSavingSettingsFragmentMethodMatch by composingFirstMethodByStrings("pref_key_dont_play_nma_video") {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;", "Ljava/lang/String;")
    definingClass("/DataSavingSettingsFragment;")
    name("onCreatePreferences")
}

internal val BytecodePatchContext.kidsBackgroundPlaybackPolicyControllerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("I", "L", "Z")
    opcodes(
        Opcode.IGET,
        Opcode.IF_NE,
        Opcode.IGET_OBJECT,
        Opcode.IF_NE,
        Opcode.IGET_BOOLEAN,
        Opcode.IF_EQ,
        Opcode.GOTO,
        Opcode.RETURN_VOID,
        Opcode.SGET_OBJECT,
        Opcode.CONST_4,
        Opcode.IF_NE,
        Opcode.IPUT_BOOLEAN,
    )
}

internal val BytecodePatchContext.musicBrowserServiceMethodMatch by composingFirstMethodByStrings("android.service.media.extra.RECENT") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes("Ljava/lang/String;", "Landroid/os/Bundle;")
    definingClass("/MusicBrowserService;")
}

internal val BytecodePatchContext.podCastConfigMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes()
    instructions(45388403L())
}
