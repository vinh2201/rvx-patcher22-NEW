package app.rvx.patches.reddit.layout.navigation

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.containsLiteralInstruction
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val BytecodePatchContext.bottomNavScreenMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    definingClass("Lcom/reddit/launch/bottomnav/BottomNavScreen;")
    custom {
        indexOfGetDimensionPixelSizeInstruction(this) >= 0
    }
}

fun indexOfGetDimensionPixelSizeInstruction(methodDef: Method) =
    methodDef.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.toString() == "Landroid/content/res/Resources;->getDimensionPixelSize(I)I"
    }

internal val BytecodePatchContext.bottomNavScreenHandlerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "L", "Z", "Landroid/view/ViewGroup;", "L")
    custom {
        indexOfGetItemsInstruction(this) >= 0 &&
                indexOfSetSelectedItemTypeInstruction(this) >= 0
    }
}

fun indexOfGetItemsInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.name == "getItems"
    }

fun indexOfSetSelectedItemTypeInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.name == "setSelectedItemType"
    }

internal fun ClassDef.getBottomNavScreenOnGlobalLayoutMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.INVOKE_VIRTUAL,
        Opcode.RETURN_VOID,
    )
    name("onGlobalLayout")
}

private const val CHAT_BUTTON_MAGIC_NUMBER = 1906671695L

internal val BytecodePatchContext.bottomNavScreenSetupBottomNavigationMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    opcodes(
        Opcode.FILLED_NEW_ARRAY,
    )
    name("invoke")
    custom {
        containsLiteralInstruction(CHAT_BUTTON_MAGIC_NUMBER) &&
                indexOfButtonsArrayInstruction(this) >= 0
    }
}

internal val BytecodePatchContext.composeBottomNavScreenMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    parameterTypes("Landroid/content/res/Resources;")
    opcodes(
        Opcode.FILLED_NEW_ARRAY,
    )
    definingClass("Lcom/reddit/launch/bottomnav/ComposeBottomNavScreen;")
    custom {
        indexOfButtonsArrayInstruction(this) >= 0
    }
}

internal fun indexOfButtonsArrayInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.FILLED_NEW_ARRAY &&
                getReference<TypeReference>()?.type?.startsWith("[Lcom/reddit/widget/bottomnav/") == true
    }
