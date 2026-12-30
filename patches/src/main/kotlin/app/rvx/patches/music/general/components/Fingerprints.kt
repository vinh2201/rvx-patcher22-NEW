package app.rvx.patches.music.general.components

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.music.utils.resourceid.chipCloud
import app.rvx.patches.music.utils.resourceid.historyMenuItem
import app.rvx.patches.music.utils.resourceid.musicTasteBuilderShelf
import app.rvx.patches.music.utils.resourceid.offlineSettingsMenuItem
import app.rvx.patches.music.utils.resourceid.playerOverlayChip
import app.rvx.patches.music.utils.resourceid.searchButton
import app.rvx.patches.music.utils.resourceid.toolTipContentView
import app.rvx.patches.music.utils.resourceid.topBarMenuItemImageView
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.chipCloudMethodMatch by composingFirstMethod {
    returnType("V")
    opcodes(
        Opcode.CONST,
        Opcode.CONST_4,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT_OBJECT,
    )
    instructions(literal(chipCloud))
}

internal val BytecodePatchContext.contentPillMethodMatch by composingFirstMethodByStrings("Content pill VE is null") {
    returnType("V")
}

internal fun ClassDef.getFloatingButtonMethodMatch() = firstMethodComposite {
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.AND_INT_LIT16,
    )
}

internal val BytecodePatchContext.floatingButtonParentMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PROTECTED, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.INVOKE_DIRECT,
    )
    instructions(259982244L())
}

internal val BytecodePatchContext.historyMenuItemMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/Menu;")
    opcodes(
        Opcode.INVOKE_INTERFACE,
        Opcode.RETURN_VOID,
    )
    instructions(literal(historyMenuItem))
    custom {
        immutableClassDef.methods.count() == 5
    }
}

internal val BytecodePatchContext.historyMenuItemOfflineTabMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/Menu;")
    opcodes(
        Opcode.INVOKE_INTERFACE,
        Opcode.RETURN_VOID,
    )
    instructions(literal(historyMenuItem))
    instructions(literal(offlineSettingsMenuItem))
}

internal val BytecodePatchContext.mediaRouteButtonMethodMatch by composingFirstMethodByStrings("MediaRouteButton") {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("Z")
}

/**
 * This fingerprint is compatible with YouTube Music 6.39.50+.
 */
internal val BytecodePatchContext.parentToolMenuMethodMatch by composingFirstMethodByStrings("pref_key_parent_tools") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    opcodes(
        Opcode.CONST_4,
        Opcode.INVOKE_VIRTUAL,
        Opcode.IGET,
    )
    name("onSettingsLoaded")
}

internal val BytecodePatchContext.playerOverlayChipMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    instructions(literal(playerOverlayChip))
}

internal val BytecodePatchContext.preferenceScreenMethodMatch by composingFirstMethod {
    returnType("V")
    definingClass("Lcom/google/android/apps/youtube/music/settings/fragment/SettingsHeadersFragment;")
    name("onCreatePreferences")
}

internal val BytecodePatchContext.searchActionViewMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    parameterTypes()
    instructions(literal(searchButton))
    definingClass("/SearchActionProvider;")
}

internal fun ClassDef.getSearchBarMethodMatch() = firstMethodComposite {
    returnType("V")
    custom {
        indexOfVisibilityInstruction(this) >= 0
    }
}

fun indexOfVisibilityInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.name == "setVisibility"
    }

internal val BytecodePatchContext.searchBarParentMethodMatch by composingFirstMethodByStrings("web_search") {
    returnType("Landroid/content/Intent;")
}

internal const val SOUND_SEARCH_BUTTON_FEATURE_FLAG = 45625491L

/**
 * This fingerprint is compatible with YouTube Music 6.48.52 ~ 8.04.53.
 */
internal val BytecodePatchContext.soundSearchLegacyMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    instructions(literal(SOUND_SEARCH_BUTTON_FEATURE_FLAG))
}

/**
 * This fingerprint is compatible with YouTube Music 6.48.52+.
 */
internal fun ClassDef.getSoundSearchMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.INVOKE_INTERFACE,
    )
}

/**
 * This fingerprint is compatible with YouTube Music 6.48.52+.
 */
internal val BytecodePatchContext.soundSearchConstructorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    parameterTypes()
    instructions(208485L())
}

internal val BytecodePatchContext.tasteBuilderConstructorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    instructions(literal(musicTasteBuilderShelf))
}

internal fun ClassDef.getTasteBuilderSyntheticMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.SYNTHETIC)
    returnType("V")
    parameterTypes("L", "Ljava/lang/Object;")
    opcodes(
        Opcode.IF_NEZ,
        Opcode.IGET_OBJECT,
    )
}

internal val BytecodePatchContext.tooltipContentViewMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    instructions(literal(toolTipContentView))
}

internal val BytecodePatchContext.topBarMenuItemImageViewMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    parameterTypes()
    instructions(literal(topBarMenuItemImageView))
}

