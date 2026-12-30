package app.rvx.patches.youtube.utils.playertype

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
import app.rvx.patches.youtube.utils.resourceid.reelWatchPlayer
import app.rvx.patches.youtube.utils.resourceid.toolbarContainerId
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import app.rvx.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val BytecodePatchContext.adProgressTextViewVisibilityMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Z")
    custom {
        indexOfAdProgressTextViewVisibilityInstruction(this) >= 0
    }
}

internal fun indexOfAdProgressTextViewVisibilityInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.toString() ==
                "Lcom/google/android/libraries/youtube/ads/player/ui/AdProgressTextView;->setVisibility(I)V"
    }

internal val BytecodePatchContext.browseIdClassMethodMatch by composingFirstMethodByStrings("VL") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.SYNTHETIC)
    returnType("Ljava/lang/Object;")
    parameterTypes("Ljava/lang/Object;", "L")
}

internal val BytecodePatchContext.componentHostMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    custom {
        immutableClassDef.superclass == "Lcom/facebook/litho/ComponentHost;" &&
                indexOfGetContextInstruction(this) >= 0
    }
}

internal fun indexOfGetContextInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.IGET_OBJECT &&
                getReference<FieldReference>()?.type == "Landroid/content/Context;"
    }

internal val BytecodePatchContext.playerTypeMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    opcodes(
        Opcode.IF_NE,
        Opcode.RETURN_VOID,
    )
    definingClass("/YouTubePlayerOverlaysLayout;")
}

internal val BytecodePatchContext.reelWatchPagerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    instructions(literal(reelWatchPlayer))
}

internal fun indexOfStringIsEmptyInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>().toString() == "Ljava/lang/String;->isEmpty()Z"
    }

internal val BytecodePatchContext.searchQueryClassMethodMatch by composingFirstMethodByStrings("force_enable_sticky_browsy_bars") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "Ljava/util/Map;")
    opcodes(
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
    )
    custom {
        indexOfStringIsEmptyInstruction(this) >= 0
    }
}

internal val BytecodePatchContext.toolbarLayoutMethodMatch by composingFirstMethod {
    instructions(literal(toolbarContainerId))
    name("<init>")
    custom {
        indexOfMainCollapsingToolbarLayoutInstruction(this) >= 0
    }
}

internal fun indexOfMainCollapsingToolbarLayoutInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.CHECK_CAST &&
                getReference<TypeReference>()?.type == "Lcom/google/android/apps/youtube/app/ui/actionbar/MainCollapsingToolbarLayout;"
    }

/**
 * Matches to https://android.googlesource.com/platform/frameworks/support/+/9eee6ba/v7/appcompat/src/android/support/v7/widget/Toolbar.java#963
 */
internal val BytecodePatchContext.appCompatToolbarBackButtonMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/graphics/drawable/Drawable;")
    parameterTypes()
    definingClass("Landroid/support/v7/widget/Toolbar;")
}

internal val BytecodePatchContext.videoStateMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes(
        "Lcom/google/android/libraries/youtube/player/features/overlay/controls/ControlsState;",
    )
    opcodes(
        Opcode.IF_EQZ,
        Opcode.IGET_OBJECT, // obfuscated parameter field name
        Opcode.IGET_OBJECT,
        Opcode.IF_NE,
    )
    custom {
        val method = this
        method.indexOfFirstInstruction {
            opcode == Opcode.INVOKE_VIRTUAL &&
                    getReference<MethodReference>()?.name == "equals"
        } >= 0
    }
}
