package app.rvx.patches.youtube.utils.webview

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.definingClass
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType


internal val BytecodePatchContext.vrWelcomeActivityOnCreateMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    definingClass("Lcom/google/android/libraries/youtube/player/features/gl/vr/VrWelcomeActivity;")
    name("onCreate")
}
