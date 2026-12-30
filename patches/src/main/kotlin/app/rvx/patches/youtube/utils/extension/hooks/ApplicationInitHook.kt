package app.rvx.patches.youtube.utils.extension.hooks

import app.rvx.util.composingFirstMethodByStrings
import app.revanced.patcher.patch.BytecodePatchContext
import app.rvx.patches.shared.extension.extensionHook

private val BytecodePatchContext.applicationInitMethodMatch by composingFirstMethodByStrings(
    "Application creation",
    "Application.onCreate",
)

/**
 * Hooks the context when the app is launched as a regular application (and is not an embedded video playback).
 */
// Extension context is the Activity itself.
internal val applicationInitHook = extensionHook(
    methodMatch = BytecodePatchContext::applicationInitMethodMatch,
)
