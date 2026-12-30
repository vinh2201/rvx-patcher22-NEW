package app.rvx.patches.shared.spans

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType


internal val BytecodePatchContext.customCharacterStyleMethodMatch by composingFirstMethod {
    returnType("Landroid/graphics/Path;")
    parameterTypes("Landroid/text/Layout;")
}

