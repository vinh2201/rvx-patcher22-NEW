package app.rvx.patches.music.general.startpage

import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

const val DEFAULT_BROWSE_ID = "FEmusic_home"

internal val BytecodePatchContext.coldStartIntentMethodMatch by composingFirstMethodByStrings(
    "android.intent.action.SEARCH",
    "com.google.android.youtube.music.action.shortcut_type",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes("Landroid/content/Intent;")
}

internal val BytecodePatchContext.coldStartUpMethodMatch by composingFirstMethodByStrings(
    "FEmusic_library_sideloaded_tracks",
    DEFAULT_BROWSE_ID,
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Ljava/lang/String;")
    parameterTypes()
    opcodes(
        Opcode.CONST_STRING,
        Opcode.RETURN_OBJECT,
    )
}

