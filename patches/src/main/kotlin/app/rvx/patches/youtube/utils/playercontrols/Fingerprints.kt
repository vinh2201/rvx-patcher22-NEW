package app.rvx.patches.youtube.utils.playercontrols

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.bottomUiContainerStub
import app.rvx.patches.youtube.utils.resourceid.controlsLayoutStub
import app.rvx.patches.youtube.utils.resourceid.fullScreenButton
import app.rvx.patches.youtube.utils.resourceid.heatseekerViewstub
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.playerControlsVisibilityEntityModelMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC)
    returnType("L")
    parameterTypes()
    opcodes(
        Opcode.IGET,
        Opcode.INVOKE_STATIC,
    )
    name("getPlayerControlsVisibility")
}

internal val BytecodePatchContext.playerTopControlsInflateMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    instructions(literal(controlsLayoutStub))
}

internal val BytecodePatchContext.playerControlsExtensionHookListenersExistMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.STATIC)
    returnType("Z")
    parameterTypes()
    name("fullscreenButtonVisibilityCallbacksExist")
    definingClass(EXTENSION_CLASS_DESCRIPTOR)
}

internal val BytecodePatchContext.playerControlsExtensionHookMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.STATIC)
    returnType("V")
    parameterTypes("Z")
    name("fullscreenButtonVisibilityChanged")
    definingClass(EXTENSION_CLASS_DESCRIPTOR)
}

internal val BytecodePatchContext.playerBottomControlsInflateMethodMatch by composingFirstMethod {
    returnType("Ljava/lang/Object;")
    parameterTypes()
    instructions(literal(bottomUiContainerStub))
}

internal val BytecodePatchContext.overlayViewInflateMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/View;")
    instructions(literal(fullScreenButton))
    instructions(literal(heatseekerViewstub))
}

/**
 * Resolves to the class found in [playerTopControlsInflateMethodMatch].
 */
internal fun ClassDef.getControlsOverlayVisibilityMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Z", "Z")
}

internal fun ClassDef.getMotionEventMethodMatch() = firstMethodComposite {
    returnType("V")
    parameterTypes("Landroid/view/MotionEvent;")
    custom {
        indexOfTranslationInstruction(this) >= 0
    }
}

internal fun indexOfTranslationInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        getReference<MethodReference>()?.name == "setTranslationY"
    }

internal const val PLAYER_BOTTOM_CONTROLS_EXPLODER_FEATURE_FLAG = 45643739L

internal val BytecodePatchContext.playerBottomControlsExploderFeatureFlagMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes()
    instructions(literal(PLAYER_BOTTOM_CONTROLS_EXPLODER_FEATURE_FLAG))
}

internal const val PLAYER_TOP_CONTROLS_EXPERIMENTAL_LAYOUT_FEATURE_FLAG = 45629424L

internal val BytecodePatchContext.playerTopControlsExperimentalLayoutFeatureFlagMethodMatch by composingFirstMethod {
    returnType("I")
    instructions(literal(PLAYER_TOP_CONTROLS_EXPERIMENTAL_LAYOUT_FEATURE_FLAG))
}

internal const val PLAYER_CONTROLS_FULLSCREEN_LARGE_BUTTON_FEATURE_FLAG = 45686474L

internal val BytecodePatchContext.playerControlsFullscreenLargeButtonsFeatureFlagMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes()
    instructions(literal(PLAYER_CONTROLS_FULLSCREEN_LARGE_BUTTON_FEATURE_FLAG))
}

internal const val PLAYER_CONTROLS_FULLSCREEN_LARGE_OVERLAY_BUTTON_FEATURE_FLAG = 45709810L

internal val BytecodePatchContext.playerControlsLargeOverlayButtonsFeatureFlagMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes()
    instructions(literal(PLAYER_CONTROLS_FULLSCREEN_LARGE_OVERLAY_BUTTON_FEATURE_FLAG))
}

internal const val PLAYER_CONTROLS_BUTTON_STROKE_FEATURE_FLAG = 45713296L

internal val BytecodePatchContext.playerControlsButtonStrokeFeatureFlagMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes()
    instructions(literal(PLAYER_CONTROLS_BUTTON_STROKE_FEATURE_FLAG))
}