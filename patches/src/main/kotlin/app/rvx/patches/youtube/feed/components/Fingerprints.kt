package app.rvx.patches.youtube.feed.components

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.bar
import app.rvx.patches.youtube.utils.resourceid.barContainerHeight
import app.rvx.patches.youtube.utils.resourceid.captionToggleContainer
import app.rvx.patches.youtube.utils.resourceid.channelListSubMenu
import app.rvx.patches.youtube.utils.resourceid.contentPill
import app.rvx.patches.youtube.utils.resourceid.drawerResults
import app.rvx.patches.youtube.utils.resourceid.expandButtonDown
import app.rvx.patches.youtube.utils.resourceid.filterBarHeight
import app.rvx.patches.youtube.utils.resourceid.horizontalCardList
import app.rvx.patches.youtube.utils.resourceid.relatedChipCloudMargin
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.breakingNewsMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    instructions(literal(horizontalCardList))
}

internal val BytecodePatchContext.captionsButtonMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    instructions(literal(captionToggleContainer))
}

internal val BytecodePatchContext.captionsButtonSyntheticMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.BRIDGE, AccessFlags.SYNTHETIC)
    returnType("Landroid/view/View;")
    parameterTypes("Landroid/content/Context;")
    instructions(literal(captionToggleContainer))
}

internal val BytecodePatchContext.channelListSubMenuMethodMatch by composingFirstMethod {
    instructions(literal(channelListSubMenu))
}

internal val BytecodePatchContext.channelListSubMenuTabletMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    instructions(literal(drawerResults))
}

internal val BytecodePatchContext.channelListSubMenuTabletSyntheticMethodMatch by composingFirstMethodByStrings("is_horizontal_drawer_context") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.SYNTHETIC)
    returnType("V")
}

internal fun ClassDef.getChannelTabBuilderMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    parameterTypes("Ljava/lang/CharSequence;", "Ljava/lang/CharSequence;", "Z", "L")
}

internal val BytecodePatchContext.channelTabRendererMethodMatch by composingFirstMethodByStrings("TabRenderer.content contains SectionListRenderer but the tab does not have a section list controller.") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "Ljava/util/List;", "I")
}

internal val BytecodePatchContext.contentPillMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "Z")
    instructions(literal(contentPill))
}

internal fun ClassDef.getElementParserMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    parameterTypes("L", "L", "[B", "L", "L")
    opcodes(
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IGET_OBJECT,
        Opcode.RETURN_OBJECT,
    )
    custom {
        indexOfBufferParserInstruction(this) >= 0
    }
}

internal fun indexOfBufferParserInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        reference?.parameterTypes?.firstOrNull() == "[B" &&
                reference.returnType.startsWith("L")
    }

internal val BytecodePatchContext.elementParserParentMethodMatch by composingFirstMethodByStrings("Element tree missing id in debug mode.") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
}

internal val BytecodePatchContext.filterBarHeightMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    opcodes(
        Opcode.CONST,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.IPUT,
    )
    instructions(literal(filterBarHeight))
}

internal val BytecodePatchContext.latestVideosButtonMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "Z")
    instructions(literal(bar))
}

internal val BytecodePatchContext.relatedChipCloudMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    instructions(literal(relatedChipCloudMargin))
}

internal val BytecodePatchContext.searchResultsChipBarMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    opcodes(
        Opcode.CONST,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
    )
    instructions(literal(barContainerHeight))
}

internal val BytecodePatchContext.showMoreButtonParentMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(expandButtonDown))
}

internal fun ClassDef.getShowMoreButtonMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    parameterTypes()
}


