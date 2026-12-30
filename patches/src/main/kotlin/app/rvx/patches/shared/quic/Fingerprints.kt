@file:Suppress("SpellCheckingInspection")

package app.rvx.patches.shared.quic

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.definingClass
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

internal val BytecodePatchContext.cronetEngineBuilderMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC)
    returnType("L")
    parameterTypes("Z")
    definingClass("/CronetEngine\$Builder;")
    name("enableQuic")
}

internal val BytecodePatchContext.experimentalCronetEngineBuilderMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC)
    returnType("L")
    parameterTypes("Z")
    definingClass("/ExperimentalCronetEngine\$Builder;")
    name("enableQuic")
}