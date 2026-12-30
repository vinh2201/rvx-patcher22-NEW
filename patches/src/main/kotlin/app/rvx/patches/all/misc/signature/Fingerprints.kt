package app.rvx.patches.all.misc.signature

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.name
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings


internal const val PACKAGE_NAME = "PACKAGE_NAME"
internal const val CERTIFICATE_BASE64 = "CERTIFICATE_BASE64"

internal val BytecodePatchContext.applicationMethodMatch by composingFirstMethod {
    returnType("V")
    custom {
        immutableClassDef.superclass == "Landroid/app/Application;"
    }
}

internal val BytecodePatchContext.spoofSignatureMethodMatch by composingFirstMethodByStrings(
    PACKAGE_NAME,
    CERTIFICATE_BASE64,
) {
    returnType("V")
    definingClass("/SpoofSignaturePatch;")
    name("<clinit>")
}
