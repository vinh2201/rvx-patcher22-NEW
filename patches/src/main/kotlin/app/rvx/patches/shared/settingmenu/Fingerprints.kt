package app.rvx.patches.shared.settingmenu

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.findPreferenceMethodMatch by composingFirstMethodByStrings("Key cannot be null") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroidx/preference/Preference;")
    parameterTypes("Ljava/lang/CharSequence;")
    definingClass("Landroidx/preference/PreferenceGroup;")
}

internal val BytecodePatchContext.removePreferenceMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    parameterTypes("Landroidx/preference/Preference;")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
    )
    definingClass("Landroidx/preference/PreferenceGroup;")
    custom {
        implementation?.instructions?.elementAt(0)?.opcode == Opcode.INVOKE_DIRECT
    }
}
