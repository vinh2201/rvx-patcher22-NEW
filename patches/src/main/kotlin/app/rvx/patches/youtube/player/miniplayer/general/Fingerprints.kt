@file:Suppress("SpellCheckingInspection")

package app.rvx.patches.youtube.player.miniplayer.general

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.floatyBarTopMargin
import app.rvx.patches.youtube.utils.resourceid.miniplayerMaxSize
import app.rvx.patches.youtube.utils.resourceid.modernMiniPlayerClose
import app.rvx.patches.youtube.utils.resourceid.modernMiniPlayerExpand
import app.rvx.patches.youtube.utils.resourceid.modernMiniPlayerForwardButton
import app.rvx.patches.youtube.utils.resourceid.modernMiniPlayerOverlayActionButton
import app.rvx.patches.youtube.utils.resourceid.modernMiniPlayerRewindButton
import app.rvx.patches.youtube.utils.resourceid.scrimOverlay
import app.rvx.patches.youtube.utils.resourceid.ytOutlinePictureInPictureWhite
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef

// region legacy miniplayer

internal val BytecodePatchContext.miniplayerDimensionsCalculatorParentMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    instructions(literal(floatyBarTopMargin))
}

/**
 * Matches using the class found in [miniplayerDimensionsCalculatorParentMethodMatch].
 */
internal fun ClassDef.getMiniplayerOverrideNoContextMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("Z")
    opcodes(
        Opcode.IGET_BOOLEAN,
    )
}

internal val BytecodePatchContext.miniplayerOverrideMethodMatch by composingFirstMethodByStrings("appName") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
}

internal val BytecodePatchContext.miniplayerResponseModelSizeCheckMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes("Ljava/lang/Object;", "Ljava/lang/Object;")
    opcodes(
        Opcode.RETURN_OBJECT,
        Opcode.CHECK_CAST,
        Opcode.CHECK_CAST,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT,
        Opcode.IF_NEZ,
    )
}

// endregion

// region modern miniplayer

internal const val MINIPLAYER_MODERN_FEATURE_KEY = 45622882L

// In later targets this feature flag does nothing and is dead code.
internal const val MINIPLAYER_MODERN_FEATURE_LEGACY_KEY = 45630429L
internal const val MINIPLAYER_DOUBLE_TAP_FEATURE_KEY = 45628823L
internal const val MINIPLAYER_DRAG_DROP_FEATURE_KEY = 45628752L
internal const val MINIPLAYER_HORIZONTAL_DRAG_FEATURE_KEY = 45658112L
internal const val MINIPLAYER_ROUNDED_CORNERS_FEATURE_KEY = 45652224L
internal const val MINIPLAYER_INITIAL_SIZE_FEATURE_KEY = 45640023L
internal const val MINIPLAYER_DISABLED_FEATURE_KEY = 45657015L
internal const val MINIPLAYER_ANIMATED_EXPAND_FEATURE_KEY = 45644360L

// If the value of this flag is FALSE, dismissing the miniplayer via swipe down is allowed.
// Currently, only YouTube 19.16.39 requires overriding this flag.
internal const val MINIPLAYER_SWIPE_TO_DISMISS_FEATURE_KEY = 45622882L

internal val BytecodePatchContext.miniplayerModernConstructorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    parameterTypes("L")
    instructions(45623000L())
}

internal val BytecodePatchContext.miniplayerModernViewParentMethodMatch by composingFirstMethodByStrings("player_overlay_modern_mini_player_controls") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Ljava/lang/String;")
    parameterTypes()
}

/**
 * Matches using the class found in [miniplayerModernViewParentMethodMatch].
 */
internal fun ClassDef.getMiniplayerModernAddViewListenerMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/View;")
}

/**
 * Matches using the class found in [miniplayerModernViewParentMethodMatch].
 */
internal fun ClassDef.getMiniplayerModernCloseButtonMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes()
    instructions(literal(modernMiniPlayerClose))
}

/**
 * Matches using the class found in [miniplayerModernViewParentMethodMatch].
 */
internal fun ClassDef.getMiniplayerModernExpandButtonMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes()
    instructions(literal(modernMiniPlayerExpand))
}

/**
 * Matches using the class found in [miniplayerModernViewParentMethodMatch].
 */
internal fun ClassDef.getMiniplayerModernExpandCloseDrawablesMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    instructions(literal(ytOutlinePictureInPictureWhite))
}

/**
 * Matches using the class found in [miniplayerModernViewParentMethodMatch].
 */
internal fun ClassDef.getMiniplayerModernForwardButtonMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes()
    instructions(literal(modernMiniPlayerForwardButton))
}

/**
 * Matches using the class found in [miniplayerModernViewParentMethodMatch].
 */
internal fun ClassDef.getMiniplayerModernOverlayViewMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    parameterTypes()
    instructions(literal(scrimOverlay))
}

/**
 * Matches using the class found in [miniplayerModernViewParentMethodMatch].
 */
internal fun ClassDef.getMiniplayerModernRewindButtonMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes()
    instructions(literal(modernMiniPlayerRewindButton))
}

/**
 * Matches using the class found in [miniplayerModernViewParentMethodMatch].
 */
internal fun ClassDef.getMiniplayerModernActionButtonMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes()
    instructions(literal(modernMiniPlayerOverlayActionButton))
}

internal val BytecodePatchContext.miniplayerMinimumSizeMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    instructions(192L())
    instructions(128L())
    instructions(literal(miniplayerMaxSize))
}

internal val BytecodePatchContext.miniplayerOnCloseHandlerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(literal(MINIPLAYER_DISABLED_FEATURE_KEY))
}

internal val BytecodePatchContext.miniplayerModernSwipeToDismissMethodMatch by composingFirstMethod {
    instructions(literal(MINIPLAYER_SWIPE_TO_DISMISS_FEATURE_KEY))
}

internal const val YOUTUBE_PLAYER_OVERLAYS_LAYOUT_CLASS_NAME =
    "Lcom/google/android/apps/youtube/app/common/player/overlay/YouTubePlayerOverlaysLayout;"

internal val BytecodePatchContext.youTubePlayerOverlaysLayoutMethodMatch by composingFirstMethod {
    definingClass(YOUTUBE_PLAYER_OVERLAYS_LAYOUT_CLASS_NAME)
}
