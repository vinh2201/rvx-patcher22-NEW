package app.rvx.patches.youtube.player.ambientmode

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

internal const val AMBIENT_MODE_IN_FULLSCREEN_FEATURE_FLAG = 45389368L

internal val BytecodePatchContext.ambientModeInFullscreenMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(AMBIENT_MODE_IN_FULLSCREEN_FEATURE_FLAG))
}

internal val BytecodePatchContext.powerSaveModeBroadcastReceiverMethodMatch by composingFirstMethodByStrings("android.os.action.POWER_SAVE_MODE_CHANGED") {
    // There are two classes that inherit [BroadcastReceiver].
    // Check the method count to find the correct class.
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/content/Context;", "Landroid/content/Intent;")
    custom {
        immutableClassDef.superclass == "Landroid/content/BroadcastReceiver;" &&
                immutableClassDef.methods.count() == 2
    }
}

internal val BytecodePatchContext.powerSaveModeSyntheticMethodMatch by composingFirstMethodByStrings("android.os.action.POWER_SAVE_MODE_CHANGED") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Ljava/lang/Object;")
}

internal val BytecodePatchContext.setFullScreenBackgroundColorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PROTECTED, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Z", "I", "I", "I", "I")
    definingClass("/YouTubePlayerViewNotForReflection;")
    name("onLayout")
}