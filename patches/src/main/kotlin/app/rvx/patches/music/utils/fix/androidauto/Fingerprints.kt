package app.rvx.patches.music.utils.fix.androidauto

import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings


internal val BytecodePatchContext.certificateCheckMethodMatch by composingFirstMethodByStrings("X509") {
    returnType("Z")
    parameterTypes("L")
}