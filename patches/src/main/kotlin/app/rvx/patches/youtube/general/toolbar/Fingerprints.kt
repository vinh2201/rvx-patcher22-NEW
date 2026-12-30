package app.rvx.patches.youtube.general.toolbar

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.actionBarRingo
import app.rvx.patches.youtube.utils.resourceid.actionBarRingoBackground
import app.rvx.patches.youtube.utils.resourceid.drawerContentView
import app.rvx.patches.youtube.utils.resourceid.menuSearch
import app.rvx.patches.youtube.utils.resourceid.p13nHeader
import app.rvx.patches.youtube.utils.resourceid.seeMoreProceedingHeader
import app.rvx.patches.youtube.utils.resourceid.voiceSearch
import app.rvx.patches.youtube.utils.resourceid.youTubeLogo
import app.rvx.patches.youtube.utils.resourceid.ytOutlineVideoCamera
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import app.rvx.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil

internal val BytecodePatchContext.actionBarRingoBackgroundMethodMatch by composingFirstMethod {
    returnType("Landroid/view/View;")
    instructions(literal(actionBarRingoBackground))
    custom {
        indexOfActionBarRingoBackgroundTabletInstruction(this) >= 0
    }
}

internal fun indexOfActionBarRingoBackgroundTabletInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_STATIC &&
                reference?.parameterTypes?.size == 1 &&
                reference.parameterTypes.firstOrNull() == "Landroid/content/Context;" &&
                reference.returnType == "Z"
    }

internal val BytecodePatchContext.actionBarRingoConstructorMethodMatch by composingFirstMethodByStrings("default") {
    returnType("V")
    custom {
        val method = this
        if (!MethodUtil.isConstructor(method)) {
            return@custom false
        }

        val parameterTypes = method.parameterTypes
        parameterTypes.size >= 5 && parameterTypes[0] == "Landroid/content/Context;"
    }
}

internal fun ClassDef.getActionBarRingoTextMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    custom {
        indexOfStartDelayInstruction(this) >= 0 &&
                indexOfActionBarRingoTextTabletInstructions(this) >= 0
    }
}

internal fun indexOfStartDelayInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.name == "setStartDelay"
    }

internal fun indexOfActionBarRingoTextTabletInstructions(method: Method) =
    method.indexOfFirstInstructionReversed(indexOfStartDelayInstruction(method)) {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_STATIC &&
                reference?.parameterTypes?.size == 1 &&
                reference.parameterTypes.firstOrNull() == "Landroid/content/Context;" &&
                reference.returnType == "Z"
    }

internal val BytecodePatchContext.attributeResolverMethodMatch by composingFirstMethodByStrings("Type of attribute is not a reference to a drawable (attr = %d, value = %s)") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Landroid/graphics/drawable/Drawable;")
    parameterTypes("Landroid/content/Context;", "I")
}

internal val BytecodePatchContext.createButtonDrawableMethodMatch by composingFirstMethod {
    instructions(literal(ytOutlineVideoCamera))
}

/**
 * Matches using the class found in [getSearchSuggestionCollectionMethodMatch].
 */
internal val BytecodePatchContext.createSearchSuggestionsMethodMatch by composingFirstMethodByStrings("ss_rds") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    parameterTypes("I", "Landroid/view/View;", "Landroid/view/ViewGroup;")
    custom {
        indexOfIteratorInstruction(this) >= 0
    }
}

internal fun indexOfIteratorInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        opcode == Opcode.INVOKE_INTERFACE &&
                getReference<MethodReference>()?.toString() == "Ljava/util/Iterator;->next()Ljava/lang/Object;"
    }

// Flag is present in YouTube 19.16, but was not used until YouTube 19.43.
// Related issue: https://github.com/inotia00/ReVanced_Extended/issues/2784
internal const val SEARCH_FRAGMENT_FEATURE_FLAG = 45353159L

internal val BytecodePatchContext.searchFragmentFeatureFlagMethodMatch by composingFirstMethod {
    instructions(literal(SEARCH_FRAGMENT_FEATURE_FLAG))
}

internal val BytecodePatchContext.drawerContentViewConstructorMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    instructions(literal(drawerContentView))
}

internal fun ClassDef.getDrawerContentViewMethodMatch() = firstMethodComposite {
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.NEW_INSTANCE,
        Opcode.INVOKE_DIRECT,
    )
    custom {
        indexOfAddViewInstruction(this) >= 0
    }
}

internal fun indexOfAddViewInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.name == "addView"
    }

/**
 * This fingerprint is compatible with YouTube v19.07.40+
 */
internal val BytecodePatchContext.imageSearchButtonConfigMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(45617544L())
}

internal fun ClassDef.getSearchSuggestionEndpointMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes()
    custom {
        indexOfIsEmptyInstruction(this) >= 0
    }
}

internal fun indexOfIsEmptyInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        opcode == Opcode.INVOKE_STATIC &&
                getReference<MethodReference>()?.toString() == "Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z"
    }

/**
 * Matches using the class found in [getSearchSuggestionEndpointMethodMatch].
 */
internal val BytecodePatchContext.searchSuggestionEndpointParentMethodMatch by composingFirstMethodByStrings("\u2026 ") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
}

/**
 * This fingerprint is compatible with versions prior to 19.46,
 * but the 'You may like' section will only appear in 19.46 and later.
 * This fingerprint is not compatible with 20.15+.
 */
internal fun ClassDef.getSearchSuggestionCollectionMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Ljava/util/Collection;", "Ljava/lang/String;")
    instructions(literal(p13nHeader))
    instructions(literal(seeMoreProceedingHeader))
}

/**
 * YouTube 19.47 ~ 20.14.
 */
internal const val ROUND_EDGE_SEARCH_BAR_FEATURE_FLAG = 45353159L

internal val BytecodePatchContext.roundEdgeSearchBarFeatureFlagMethodMatch by composingFirstMethod {
    instructions(literal(ROUND_EDGE_SEARCH_BAR_FEATURE_FLAG))
}

internal fun ClassDef.getSearchBarMethodMatch() = firstMethodComposite {
    returnType("V")
    parameterTypes("Ljava/lang/String;")
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.IF_EQZ,
        Opcode.IGET_BOOLEAN,
        Opcode.IF_EQZ,
    )
    custom {
        val method = this
        method.indexOfFirstInstructionReversed {
            getReference<MethodReference>()?.name == "isEmpty"
        } >= 0
    }
}

internal val BytecodePatchContext.searchBarParentMethodMatch by composingFirstMethodByStrings("voz-target-id") {
    returnType("Landroid/view/View;")
    instructions(literal(voiceSearch))
}

internal fun ClassDef.getToolbarSearchButtonMethodMatch() = firstMethodComposite {
    returnType("V")
    parameterTypes("Landroid/view/MenuItem;")
    custom {
        indexOfShowAsActionInstruction(this) >= 0
    }
}

internal fun indexOfShowAsActionInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        getReference<MethodReference>()?.name == "setShowAsAction"
    }

internal val BytecodePatchContext.toolbarSearchButtonLabelMethodMatch by composingFirstMethod {
    returnType("Ljava/lang/CharSequence;")
    instructions(literal(menuSearch))
}

internal val BytecodePatchContext.voiceInputControllerParentMethodMatch by composingFirstMethodByStrings("VoiceInputController") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("[B", "Z")
}

internal fun ClassDef.getVoiceInputControllerMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    parameterTypes()
    custom {
        val method = this
        method.indexOfFirstInstruction {
            opcode == Opcode.INVOKE_VIRTUAL &&
                    getReference<MethodReference>()?.name == "resolveActivity"
        } >= 0
    }
}

internal val BytecodePatchContext.searchResultMethodMatch by composingFirstMethodByStrings(
    "search_filter_chip_applied",
    "search_original_chip_query",
) {
    returnType("Landroid/view/View;")
    instructions(literal(voiceSearch))
}

internal val BytecodePatchContext.setActionBarRingoMethodMatch by composingFirstMethod {
    returnType("L")
    parameterTypes("L", "L")
    opcodes(
        Opcode.IF_NEZ,
        Opcode.SGET_OBJECT,
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_STATIC,
    )
    instructions(literal(actionBarRingo))
}

@Suppress("SpellCheckingInspection")
internal val BytecodePatchContext.yoodlesImageViewMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    parameterTypes("L", "L")
    instructions(literal(youTubeLogo))
}

internal fun ClassDef.getYouActionBarMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.IF_EQZ,
    )
}
