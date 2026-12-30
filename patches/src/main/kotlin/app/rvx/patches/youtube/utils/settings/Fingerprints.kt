package app.rvx.patches.youtube.utils.settings

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.appearance
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef

internal val BytecodePatchContext.clientContextBodyBuilderMethodMatch by composingFirstMethodByStrings(
    "country",
    "\u200e\u200f\u200e\u200e",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
}

internal val BytecodePatchContext.settingsFragmentStylePrimaryMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes(
        "Ljava/lang/String;",
        "Ljava/util/List;",
        "Landroidx/preference/Preference;",
        "Lj${'$'}/util/Optional;",
        "Lj${'$'}/util/Optional;",
    )
}

internal fun ClassDef.getSettingsFragmentStyleSecondaryMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Ljava/util/List;", "Landroidx/preference/Preference;")
}

internal val BytecodePatchContext.themeSetterSystemMethodMatch by composingFirstMethod {
    returnType("L")
    instructions(literal(appearance))
}

internal val BytecodePatchContext.baseHostActivityOnCreateMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    name("onCreate")
    custom {
        immutableClassDef.endsWith("/BaseHostActivity;")
    }
}

internal val BytecodePatchContext.youtubeHostActivityOnCreateMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("Landroid/os/Bundle;")
    name("onCreate")
    custom {
        immutableClassDef.endsWith("/YouTubeHostActivity;")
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

internal val BytecodePatchContext.userInterfaceThemeEnumMethodMatch by composingFirstMethodByStrings(
    "USER_INTERFACE_THEME_UNKNOWN",
    "USER_INTERFACE_THEME_LIGHT",
    "USER_INTERFACE_THEME_DARK",
) {
    returnType("V")
    name("<clinit>")
}