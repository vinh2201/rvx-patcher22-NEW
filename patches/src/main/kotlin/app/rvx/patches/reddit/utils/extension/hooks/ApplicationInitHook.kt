package app.rvx.patches.reddit.utils.extension.hooks

import app.revanced.patcher.name
import app.revanced.patcher.definingClass
import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.patch.BytecodePatchContext
import app.rvx.patches.shared.extension.extensionHook

private val BytecodePatchContext.applicationInitMethodMatch by composingFirstMethod {
    definingClass("/FrontpageApplication;")
    name("onCreate")
}

internal val applicationInitHook = extensionHook(
    methodMatch = BytecodePatchContext::applicationInitMethodMatch,
)
