package app.rvx.patches.youtube.utils.navigation

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.general.navigation.navigationBarComponentsPatch
import app.rvx.patches.youtube.utils.YOUTUBE_PIVOT_BAR_CLASS_TYPE
import app.rvx.patches.youtube.utils.resourceid.bottomBarContainer
import app.rvx.patches.youtube.utils.resourceid.imageOnlyTab
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.initializeBottomBarContainerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    instructions(literal(bottomBarContainer))
    custom {
        AccessFlags.SYNTHETIC.isSet(immutableClassDef.accessFlags) &&
                indexOfLayoutChangeListenerInstruction(this) >= 0
    }
}

internal fun indexOfLayoutChangeListenerInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.toString() == "Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View${'$'}OnLayoutChangeListener;)V"
    }

internal fun ClassDef.getInitializeButtonsMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    instructions(literal(imageOnlyTab))
}

/**
 * Extension method, used for callback into to other patches.
 * Specifically, [navigationBarComponentsPatch].
 */
internal val BytecodePatchContext.navigationBarHookCallbackMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.STATIC)
    returnType("V")
    parameterTypes(EXTENSION_NAVIGATION_BUTTON_DESCRIPTOR, "Landroid/view/View;")
    name("navigationTabCreatedCallback")
    definingClass(EXTENSION_CLASS_DESCRIPTOR)
}

/**
 * Resolves to the Enum class that looks up ordinal -> instance.
 */
internal val BytecodePatchContext.navigationEnumMethodMatch by composingFirstMethodByStrings(
    "PIVOT_HOME",
    "TAB_SHORTS",
    "CREATION_TAB_LARGE",
    "PIVOT_SUBSCRIPTIONS",
    "TAB_ACTIVITY",
    "VIDEO_LIBRARY_WHITE",
    "INCOGNITO_CIRCLE",
) {
    exactAccessFlags(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR)
}

internal val BytecodePatchContext.pivotBarButtonsCreateDrawableViewMethodMatch by composingFirstMethod {
    // Method has different number of parameters in some app targets.
    // Parameters are checked in custom fingerprint.
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    definingClass(YOUTUBE_PIVOT_BAR_CLASS_TYPE)
    custom {
        // Only one this has a Drawable parameter.
                parameterTypes.firstOrNull() == "Landroid/graphics/drawable/Drawable;"
    }
}

/**
 * 20.21 - 20.27?
 */
internal val BytecodePatchContext.pivotBarButtonsCreateResourceIntViewMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    definingClass(YOUTUBE_PIVOT_BAR_CLASS_TYPE)
    custom {
        // Only one view creation this has an int first parameter.
                parameterTypes.firstOrNull() == "I"
    }
}


internal val BytecodePatchContext.pivotBarButtonsCreateResourceViewMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    parameterTypes("L", "Z", "I", "L")
    definingClass(YOUTUBE_PIVOT_BAR_CLASS_TYPE)
}

internal fun indexOfSetViewSelectedInstruction(method: Method) = method.indexOfFirstInstruction {
    opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>()?.name == "setSelected"
}

internal val BytecodePatchContext.pivotBarButtonsViewSetSelectedMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("I", "Z")
    definingClass(YOUTUBE_PIVOT_BAR_CLASS_TYPE)
    custom {
        indexOfSetViewSelectedInstruction(this) >= 0
    }
}

internal val BytecodePatchContext.pivotBarConstructorMethodMatch by composingFirstMethodByStrings("com.google.android.apps.youtube.app.endpoint.flags") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
}

