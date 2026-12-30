package app.rvx.patches.music.utils

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.music.utils.resourceid.varispeedUnavailableTitle
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef

internal const val ACTION_BAR_POSITION_FEATURE_FLAG = 45658717L

internal val BytecodePatchContext.actionBarPositionFeatureFlagMethodMatch by composingFirstMethod {
    returnType("Z")
    parameterTypes()
    instructions(literal(ACTION_BAR_POSITION_FEATURE_FLAG))
}

internal val BytecodePatchContext.pendingIntentReceiverMethodMatch by composingFirstMethodByStrings(
    "YTM Dislike",
    "YTM Next",
    "YTM Previous",
) {
    returnType("V")
    definingClass("/PendingIntentReceiver;")
}

internal val BytecodePatchContext.playbackSpeedBottomSheetMethodMatch by composingFirstMethodByStrings("PLAYBACK_RATE_MENU_BOTTOM_SHEET_FRAGMENT") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
}

internal val BytecodePatchContext.playbackRateBottomSheetClassMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    instructions(literal(varispeedUnavailableTitle))
}

internal fun ClassDef.getPlaybackSpeedMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.CHECK_CAST,
        Opcode.CONST_HIGH16,
        Opcode.INVOKE_VIRTUAL,
    )
}

internal val BytecodePatchContext.playbackSpeedParentMethodMatch by composingFirstMethodByStrings("BT metadata: %s, %s, %s") {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
}
