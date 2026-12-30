package app.rvx.patches.shared.comments

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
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
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val BytecodePatchContext.engagementPanelIdMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Ljava/lang/String;")
    parameterTypes("L")
    opcodes(
        Opcode.IGET,
        Opcode.CONST_16,
        Opcode.IF_NE,
        Opcode.IGET_OBJECT,
        Opcode.CHECK_CAST,
    )
    instructions(18L())
}

internal val BytecodePatchContext.engagementPanelRecyclerViewMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(49399797L())
    custom {
        val classDef = immutableClassDef
        val method = this
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
                classDef.fields.find { field -> field.type == "Lcom/google/android/libraries/youtube/rendering/ui/widget/loadingframe/LoadingFrameLayout;" } != null &&
                classDef.fields.find { field -> field.type == "Lj\$/util/Optional;" } != null &&
                indexOfRecyclerViewInstruction(method) >= 0 &&
                indexOfIfPresentInstruction(method) >= 0
    }
}

internal fun ClassDef.getRecyclerViewOptionalMethodMatch() = firstMethodComposite {
    returnType("Lj\$/util/Optional;")
    parameterTypes()
    custom {
        indexOfRecyclerViewInstruction(this) >= 0
    }
}

internal fun indexOfRecyclerViewInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.CHECK_CAST &&
                getReference<TypeReference>()?.type == "Landroid/support/v7/widget/RecyclerView;"
    }

internal fun indexOfIfPresentInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.name == "ifPresent"
    }

internal fun ClassDef.getEngagementPanelTitleMethodMatch() = firstMethodComposite {
    instructions(literal(informationButton))
    instructions(literal(modernTitle))
    instructions(literal(title))
}

internal val BytecodePatchContext.engagementPanelTitleParentMethodMatch by composingFirstMethodByStrings("[EngagementPanelTitleHeader] Cannot remove action buttons from header as the child count is out of sync. Buttons to remove exceed current header child count.")

internal val BytecodePatchContext.recyclerViewSmoothScrollToPositionMethodMatch by composingFirstMethodByStrings("Cannot smooth scroll without a LayoutManager set. Call setLayoutManager with a non-null argument.") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("I")
}
