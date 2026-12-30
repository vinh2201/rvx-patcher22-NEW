package app.rvx.patches.youtube.general.navigation

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.YOUTUBE_PIVOT_BAR_CLASS_TYPE
import app.rvx.patches.youtube.utils.resourceid.actionBarSearchResultsViewMic
import app.rvx.patches.youtube.utils.resourceid.newContentCount
import app.rvx.patches.youtube.utils.resourceid.newContentDot
import app.rvx.patches.youtube.utils.resourceid.searchBox
import app.rvx.patches.youtube.utils.resourceid.searchQuery
import app.rvx.patches.youtube.utils.resourceid.youTubeLogo
import app.rvx.patches.youtube.utils.resourceid.ytFillBell
import app.rvx.patches.youtube.utils.resourceid.ytOutlineLibrary
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val UNKNOWN_STRING = "UNKNOWN"
internal const val SEARCH_STRING = "SEARCH"
internal const val SEARCH_CAIRO_STRING = "SEARCH_CAIRO"
internal const val TAB_ACTIVITY_STRING = "TAB_ACTIVITY"
internal const val TAB_ACTIVITY_CAIRO_STRING = "TAB_ACTIVITY_CAIRO"

internal val BytecodePatchContext.actionBarSearchResultsMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    instructions(literal(actionBarSearchResultsViewMic))
    instructions(literal(searchQuery))
}

internal val BytecodePatchContext.imageEnumConstructorMethodMatch by composingFirstMethodByStrings(
    UNKNOWN_STRING,
    SEARCH_STRING,
    TAB_ACTIVITY_STRING,
) {
    returnType("V")
}

internal val BytecodePatchContext.pivotBarBuilderMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(newContentCount))
    instructions(literal(newContentDot))
    name("<init>")
    custom {
        val classDef = immutableClassDef
        classDef.fields.find { it.type.endsWith("/PivotBar;") } != null
    }
}

internal val BytecodePatchContext.pivotBarChangedMethodMatch by composingFirstMethod {
    returnType("V")
    opcodes(
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT,
    )
    definingClass("/PivotBar;")
    name("onConfigurationChanged")
}

internal val BytecodePatchContext.pivotBarSetTextMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    parameterTypes(
        YOUTUBE_PIVOT_BAR_CLASS_TYPE,
        "Landroid/widget/TextView;",
        "Ljava/lang/CharSequence;",
    )
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.RETURN_VOID,
    )
    name("<init>")
}

internal val BytecodePatchContext.pivotBarStyleMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT,
        Opcode.XOR_INT_2ADDR,
    )
    definingClass("/PivotBar;")
}

// 19.37 ~
internal val BytecodePatchContext.searchBarOnClickListenerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    parameterTypes("L", "L")
    instructions(literal(searchBox))
    instructions(literal(youTubeLogo))
}

// ~ 19.36
internal val BytecodePatchContext.searchBarOnClickListenerLegacyMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/View;", "L", "Z", "Z")
    instructions(literal(searchBox))
    instructions(literal(youTubeLogo))
}

internal val BytecodePatchContext.setEnumMapMethodMatch by composingFirstMethod {
    instructions(literal(ytFillBell))
}

internal val BytecodePatchContext.setEnumMapSecondaryMethodMatch by composingFirstMethod {
    instructions(literal(ytOutlineLibrary))
}

internal const val TRANSLUCENT_NAVIGATION_BAR_FEATURE_FLAG = 45630927L

internal val BytecodePatchContext.translucentNavigationBarMethodMatch by composingFirstMethod {
    instructions(literal(TRANSLUCENT_NAVIGATION_BAR_FEATURE_FLAG))
}