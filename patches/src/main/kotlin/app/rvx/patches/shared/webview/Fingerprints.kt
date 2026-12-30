package app.rvx.patches.shared.webview

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType


internal val BytecodePatchContext.webViewHostActivityOnCreateMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    name("onCreate")
    custom {
        immutableClassDef.endsWith("/WebViewHostActivity;")
    }
}