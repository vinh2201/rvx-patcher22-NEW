package app.rvx.patches.music.general.splash

import app.revanced.patcher.custom
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.music.utils.resourceid.mainActivityLaunchAnimation
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstructionReversed
import app.rvx.util.indexOfFirstLiteralInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val CAIRO_SPLASH_ANIMATION_FEATURE_FLAG = 45635386L

/**
 * This fingerprint is compatible with YouTube Music v7.06.53+
 */
internal val BytecodePatchContext.cairoSplashAnimationConfigMethodMatch by composingFirstMethodByStrings("sa_e") {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    custom handler@{
        if (definingClass != "Lcom/google/android/apps/youtube/music/activities/MusicActivity;")
            return@handler false
        if (name != "onCreate")
            return@handler false
        if (indexOfSetContentViewInstruction(this) < 0)
            return@handler false

        indexOfFirstLiteralInstruction(CAIRO_SPLASH_ANIMATION_FEATURE_FLAG) >= 0
                || indexOfFirstLiteralInstruction(mainActivityLaunchAnimation) >= 0
    }
}

internal fun indexOfSetContentViewInstruction(method: Method, startIndex: Int? = null) =
    method.indexOfFirstInstructionReversed(startIndex) {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.name == "setContentView"
    }

