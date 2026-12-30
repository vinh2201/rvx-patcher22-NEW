package app.rvx.patches.reddit.utils.settings

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.reddit.utils.extension.Constants.EXTENSION_PATH
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.acknowledgementsLabelBuilderMethodMatch by composingFirstMethodByStrings("onboardingAnalytics") {
    returnType("Z")
    parameterTypes("Landroidx/preference/Preference;")
    custom {
        definingClass.startsWith("Lcom/reddit/screen/settings/preferences/")
    }
}

internal val BytecodePatchContext.ossLicensesMenuActivityOnCreateMethodMatch by composingFirstMethod {
    returnType("V")
    opcodes(
        Opcode.IGET_BOOLEAN,
        Opcode.IF_EQZ,
        Opcode.INVOKE_STATIC,
    )
    definingClass("/OssLicensesMenuActivity;")
    name("onCreate")
}

internal val BytecodePatchContext.redditInternalFeaturesMethodMatch by composingFirstMethodByStrings("RELEASE") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    custom {
        !definingClass.startsWith("Lcom/")
    }
}

internal val BytecodePatchContext.settingsStatusLoadMethodMatch by composingFirstMethod {
    definingClass("$EXTENSION_PATH/settings/SettingsStatus;")
    name("load")
}