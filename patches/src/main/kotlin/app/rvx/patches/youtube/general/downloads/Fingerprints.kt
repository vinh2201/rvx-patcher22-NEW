package app.rvx.patches.youtube.general.downloads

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
import app.rvx.util.parametersEqual
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil

private val ENDS_WITH_PARAMETER_LIST = listOf(
    "Lcom/google/android/apps/youtube/app/offline/ui/OfflineArrowView;",
    "I",
    "Landroid/view/View${'$'}OnClickListener;"
)

internal val BytecodePatchContext.accessibilityOfflineButtonSyncMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    custom {
        val method = this
        if (!MethodUtil.isConstructor(method)) {
            return@custom false
        }
        val parameterTypes = method.parameterTypes
        val parameterSize = parameterTypes.size
        if (parameterSize < 6) {
            return@custom false
        }

        val endsWithMethodParameterList = parameterTypes.slice(parameterSize - 3..<parameterSize)
        parametersEqual(ENDS_WITH_PARAMETER_LIST, endsWithMethodParameterList)
    }
}

internal val BytecodePatchContext.downloadPlaylistButtonOnClickMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    opcodes(
        Opcode.INVOKE_VIRTUAL_RANGE,
    )
    custom {
        indexOfPlaylistDownloadActionInvokeInstruction(this) >= 0
    }
}

internal fun indexOfPlaylistDownloadActionInvokeInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.parameterTypes ==
                listOf(
                    "Ljava/lang/String;",
                    "Lcom/google/android/apps/youtube/app/offline/ui/OfflineArrowView;",
                    "I",
                    "Landroid/view/View${'$'}OnClickListener;"
                )
    }

internal val BytecodePatchContext.offlinePlaylistEndpointMethodMatch by composingFirstMethodByStrings("Object is not an offlineable playlist: ") {
    returnType("V")
}

internal val BytecodePatchContext.offlineVideoEndpointMethodMatch by composingFirstMethodByStrings("Object is not an offlineable video: ") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes(
        "Ljava/util/Map;",
        "L",
        "Ljava/lang/String", // VideoId
        "L",
    )
}

internal fun ClassDef.getSetPlaylistDownloadButtonVisibilityMethodMatch() = firstMethodComposite {
    returnType("V")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.IF_NEZ,
        Opcode.IGET,
        Opcode.CONST_4,
    )
}