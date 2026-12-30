package app.rvx.patches.music.utils.webview

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.definingClass
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType


internal val BytecodePatchContext.carAppPermissionActivityOnCreateMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    definingClass("Landroidx/car/app/CarAppPermissionActivity;")
    name("onCreate")
}
