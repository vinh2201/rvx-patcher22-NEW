package app.rvx.patches.youtube.general.startpage

import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.browseIdMethodMatch by composingFirstMethodByStrings("FEwhat_to_watch") {
    returnType("Lcom/google/android/apps/youtube/app/common/ui/navigation/PaneDescriptor;")
    parameterTypes()
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.RETURN_OBJECT,
    )
}

internal val BytecodePatchContext.intentMethodMatch by composingFirstMethodByStrings("has_handled_intent") {
    parameterTypes("Landroid/content/Intent;")
}
