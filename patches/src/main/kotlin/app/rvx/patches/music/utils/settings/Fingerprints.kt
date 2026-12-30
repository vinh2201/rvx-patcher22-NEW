package app.rvx.patches.music.utils.settings

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.accountIdentityConstructorMethodMatch by composingFirstMethodByStrings("Null getDataSyncId") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
}

internal val BytecodePatchContext.googleApiActivityMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    definingClass("/GoogleApiActivity;")
    name("onCreate")
}

internal val BytecodePatchContext.preferenceMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PROTECTED)
    returnType("V")
    parameterTypes("Z")
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_INTERFACE,
    )
    definingClass("Landroidx/preference/Preference;")
}

internal val BytecodePatchContext.settingsHeadersFragmentMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
    )
    definingClass("/SettingsHeadersFragment;")
    name("onCreate")
}

internal val BytecodePatchContext.baseHostActivityOnCreateMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    name("onCreate")
    custom {
        immutableClassDef.endsWith("/BaseHostActivity;")
    }
}

internal val BytecodePatchContext.youtubeMusicHostActivityOnCreateMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    name("onCreate")
    custom {
        immutableClassDef.endsWith("/YouTubeMusicHostActivity;")
    }
}

internal val BytecodePatchContext.licenseMenuActivityOnCreateMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    name("onCreate")
    custom {
        immutableClassDef.endsWith("/LicenseMenuActivity;")
    }
}
