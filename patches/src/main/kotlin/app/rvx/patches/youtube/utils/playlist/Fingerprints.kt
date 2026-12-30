package app.rvx.patches.youtube.utils.playlist

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal val BytecodePatchContext.editPlaylistConstructorMethodMatch by composingFirstMethodByStrings("browse/edit_playlist") {
    returnType("V")
}

internal fun ClassDef.getEditPlaylistMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Ljava/util/List;")
    opcodes(
        Opcode.CHECK_CAST,
        Opcode.IGET_OBJECT,
    )
}

internal val BytecodePatchContext.playlistEndpointMethodMatch by composingFirstMethod {
    returnType("L")
    parameterTypes("L", "Ljava/lang/String;")
    custom {
        val method = this
        method.indexOfFirstInstruction {
            opcode == Opcode.SGET_OBJECT &&
                    getReference<FieldReference>()?.name == "playlistEditEndpoint"
        } >= 0 && indexOfSetVideoIdInstruction(method) >= 0
    }
}

internal fun indexOfSetVideoIdInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.IPUT_OBJECT &&
                getReference<FieldReference>()?.type == "Ljava/lang/String;"
    }
