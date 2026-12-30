package app.rvx.patches.shared.trackingurlhook

import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef

internal fun ClassDef.getTrackingUrlModelMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/net/Uri;")
    parameterTypes()
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT_OBJECT,
    )
}

/**
 * On YouTube, this class is 'Lcom/google/android/libraries/youtube/innertube/model/player/TrackingUrlModel;'
 * On YouTube Music, class names are obfuscated.
 */
internal val BytecodePatchContext.trackingUrlModelToStringMethodMatch by composingFirstMethodByStrings(
    "@",
    "baseUrl->",
    "params->",
    "headers->",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Ljava/lang/String;")
    parameterTypes()
}
