package app.rvx.patches.youtube.general.components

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
import app.rvx.patches.youtube.utils.resourceid.accountSwitcherAccessibility
import app.rvx.patches.youtube.utils.resourceid.compactLink
import app.rvx.patches.youtube.utils.resourceid.compactListItem
import app.rvx.patches.youtube.utils.resourceid.editSettingsAction
import app.rvx.patches.youtube.utils.resourceid.fab
import app.rvx.patches.youtube.utils.resourceid.pairWithTVKey
import app.rvx.patches.youtube.utils.resourceid.toolTipContentView
import app.rvx.patches.youtube.utils.resourceid.ytCallToAction
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun ClassDef.getAccountListMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PROTECTED, AccessFlags.FINAL, AccessFlags.SYNTHETIC)
    returnType("V")
    instructions(literal(ytCallToAction))
}

internal val BytecodePatchContext.accountListParentMethodMatch by composingFirstMethod {
    instructions(literal(compactListItem))
}

internal fun ClassDef.getAccountMenuMethodMatch() = firstMethodComposite {
    returnType("V")
    opcodes(
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_STATIC,
        Opcode.IGET,
        Opcode.AND_INT_LIT16,
    )
}

internal val BytecodePatchContext.accountMenuParentMethodMatch by composingFirstMethod {
    opcodes(
        Opcode.CONST,
        Opcode.CONST_4,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
    )
    instructions(literal(compactLink))
}

internal val BytecodePatchContext.accountSwitcherAccessibilityLabelMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("L", "Ljava/lang/Object;")
    instructions(literal(accountSwitcherAccessibility))
}

internal val BytecodePatchContext.appBlockingCheckResultToStringMethodMatch by composingFirstMethodByStrings("AppBlockingCheckResult{intent=") {
    returnType("Ljava/lang/String;")
}

internal val BytecodePatchContext.floatingMicrophoneMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.IGET_BOOLEAN,
        Opcode.IF_EQZ,
    )
    instructions(literal(fab))
}

internal val BytecodePatchContext.pipNotificationMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    instructions(literal(editSettingsAction))
}

internal val BytecodePatchContext.preferenceScreenMethodMatch by composingFirstMethodByStrings(":android:show_fragment_args") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    custom {
        AccessFlags.SYNTHETIC.isSet(immutableClassDef.accessFlags) &&
                indexOfPreferenceScreenInstruction(this) >= 0
    }
}

internal fun indexOfPreferenceScreenInstruction(method: Method) =
    method.indexOfFirstInstructionReversed {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_VIRTUAL &&
                reference?.returnType == "Landroidx/preference/PreferenceScreen;" &&
                reference.parameterTypes.isEmpty()
    }

internal val BytecodePatchContext.preferencePairWithTVMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Ljava/lang/Object;")
    instructions(literal(pairWithTVKey))
    custom {
        AccessFlags.SYNTHETIC.isSet(immutableClassDef.accessFlags)
    }
}

internal val BytecodePatchContext.tooltipContentFullscreenMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(45384061L())
}

internal val BytecodePatchContext.tooltipContentViewMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    instructions(literal(toolTipContentView))
}

internal const val TRANSLUCENT_STATUS_BAR_PRIMARY_FEATURE_FLAG = 45400535L
internal const val TRANSLUCENT_STATUS_BAR_SECONDARY_FEATURE_FLAG = 45632194L

internal val BytecodePatchContext.translucentStatusBarPrimaryFeatureFlagMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(literal(TRANSLUCENT_STATUS_BAR_PRIMARY_FEATURE_FLAG))
}

internal val BytecodePatchContext.translucentStatusBarSecondaryFeatureFlagMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(literal(TRANSLUCENT_STATUS_BAR_SECONDARY_FEATURE_FLAG))
}

