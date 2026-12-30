package app.rvx.patches.youtube.player.fullscreen

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.appRelatedEndScreenResults
import app.rvx.patches.youtube.utils.resourceid.fullScreenEngagementPanel
import app.rvx.patches.youtube.utils.resourceid.playerVideoTitleView
import app.rvx.patches.youtube.utils.resourceid.quickActionsElementContainer
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

internal val BytecodePatchContext.broadcastReceiverMethodMatch by composingFirstMethodByStrings(
    "android.intent.action.SCREEN_ON",
    "android.intent.action.SCREEN_OFF",
    "android.intent.action.BATTERY_CHANGED",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/content/Context;", "Landroid/content/Intent;")
    custom {
        immutableClassDef.superclass == "Landroid/content/BroadcastReceiver;"
    }
}

internal val BytecodePatchContext.fullScreenEngagementPanelMethodMatch by composingFirstMethod {
    returnType("L")
    parameterTypes("L")
    instructions(literal(fullScreenEngagementPanel))
}

/**
 * This fingerprint is compatible with YouTube v18.42.41+
 */
internal val BytecodePatchContext.landScapeModeConfigMethodMatch by composingFirstMethod {
    returnType("Z")
    instructions(45446428L())
}

internal val BytecodePatchContext.playerTitleViewMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(playerVideoTitleView))
}

internal val BytecodePatchContext.quickActionsElementSyntheticMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/View;")
    instructions(literal(quickActionsElementContainer))
    custom {
        AccessFlags.SYNTHETIC.isSet(immutableClassDef.accessFlags)
    }
}

internal val BytecodePatchContext.relatedEndScreenResultsMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(appRelatedEndScreenResults))
}

