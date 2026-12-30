package app.rvx.patches.youtube.general.loadingscreen

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.patch.BytecodePatchContext


internal const val GRADIENT_LOADING_SCREEN_AB_CONSTANT = 45412406L

internal val BytecodePatchContext.useGradientLoadingScreenMethodMatch by composingFirstMethod {
    instructions(literal(GRADIENT_LOADING_SCREEN_AB_CONSTANT))
}
