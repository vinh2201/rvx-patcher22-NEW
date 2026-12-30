package app.rvx.patches.youtube.player.buttons

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.cfFullscreenButton
import app.rvx.patches.youtube.utils.resourceid.fadeDurationFast
import app.rvx.patches.youtube.utils.resourceid.fullScreenButton
import app.rvx.patches.youtube.utils.resourceid.musicAppDeeplinkButtonView
import app.rvx.patches.youtube.utils.resourceid.playerCollapseButton
import app.rvx.patches.youtube.utils.resourceid.titleAnchor
import app.rvx.patches.youtube.utils.resourceid.youTubeControlsOverlaySubtitleButton
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.containsLiteralInstruction
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef

internal val BytecodePatchContext.fullScreenButtonMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/View;")
    custom handler@{
        if (!containsLiteralInstruction(fullScreenButton))
            return@handler false

        containsLiteralInstruction(fadeDurationFast) // YouTube 18.29.38 ~ YouTube 19.18.41
                || containsLiteralInstruction(cfFullscreenButton) // YouTube 19.19.39 ~
    }
}

internal const val LITHO_SUBTITLE_BUTTON_FEATURE_FLAG = 45421555L

/**
 * Added in YouTube v18.31.40
 *
 * When this value is TRUE, litho subtitle button is used.
 * In this case, the empty area remains, so set this value to FALSE.
 */
internal val BytecodePatchContext.lithoSubtitleButtonConfigMethodMatch by composingFirstMethod {
    instructions(literal(LITHO_SUBTITLE_BUTTON_FEATURE_FLAG))
}

internal fun ClassDef.getMusicAppDeeplinkButtonMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Z", "Z")
}

internal val BytecodePatchContext.musicAppDeeplinkButtonParentMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(musicAppDeeplinkButtonView))
}

internal val BytecodePatchContext.playerControlsVisibilityModelMethodMatch by composingFirstMethodByStrings(
    "Missing required properties:",
    "hasNext",
    "hasPrevious",
) {
    opcodes(
        Opcode.INVOKE_DIRECT_RANGE,
    )
}

internal val BytecodePatchContext.titleAnchorMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(playerCollapseButton))
    instructions(literal(titleAnchor))
}

/**
 * The parameters of the method have changed in YouTube v18.31.40.
 * Therefore, this fingerprint does not check the method's parameters.
 *
 * This fingerprint is compatible from YouTube v18.25.40 to YouTube v18.45.43
 */
internal val BytecodePatchContext.youtubeControlsOverlaySubtitleButtonMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("L")
    instructions(literal(youTubeControlsOverlaySubtitleButton))
}