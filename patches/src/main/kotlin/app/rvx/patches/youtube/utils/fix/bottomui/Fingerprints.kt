package app.rvx.patches.youtube.utils.fix.bottomui

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType


internal const val FULLSCREEN_BUTTON_POSITION_FEATURE_FLAG = 45627640L
internal const val FULLSCREEN_BUTTON_VIEW_STUB_FEATURE_FLAG = 45617294L
internal const val PLAYER_BOTTOM_CONTROLS_EXPLODER_FEATURE_FLAG = 45643739L

internal val BytecodePatchContext.fullscreenButtonPositionMethodMatch by composingFirstMethod {
    returnType("Z")
    instructions(literal(FULLSCREEN_BUTTON_POSITION_FEATURE_FLAG))
}

internal val BytecodePatchContext.fullscreenButtonViewStubMethodMatch by composingFirstMethod {
    returnType("Z")
    instructions(literal(FULLSCREEN_BUTTON_VIEW_STUB_FEATURE_FLAG))
}

internal val BytecodePatchContext.playerBottomControlsExploderFeatureFlagMethodMatch by composingFirstMethod {
    returnType("Z")
    instructions(literal(PLAYER_BOTTOM_CONTROLS_EXPLODER_FEATURE_FLAG))
}
