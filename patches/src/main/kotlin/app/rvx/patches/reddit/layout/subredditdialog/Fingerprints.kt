package app.rvx.patches.reddit.layout.subredditdialog

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.name
import app.revanced.patcher.opcodes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.reddit.utils.resourceid.nsfwDialogTitle
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.frequentUpdatesSheetScreenMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Landroid/view/View;")
    opcodes(
        Opcode.CONST,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.CHECK_CAST,
        Opcode.IF_EQZ,
    )
    definingClass("Lcom/reddit/screens/pager/FrequentUpdatesSheetScreen;")
}

internal val BytecodePatchContext.frequentUpdatesHandlerMethodMatch by composingFirstMethodByStrings("subreddit_name") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Ljava/lang/Object;")
    name("invokeSuspend")
    custom {
        immutableClassDef.type.startsWith("Lcom/reddit/screens/pager/FrequentUpdatesHandler${'$'}handleFrequentUpdates${'$'}") &&
                listOfIsLoggedInInstruction(this).isNotEmpty()
    }
}

fun listOfIsLoggedInInstruction(method: Method) =
    method.implementation?.instructions
        ?.withIndex()
        ?.filter { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            instruction.opcode == Opcode.INVOKE_INTERFACE &&
                    reference is MethodReference &&
                    reference.name == "isLoggedIn" &&
                    reference.returnType == "Z"
        }
        ?.map { (index, _) -> index }
        ?.reversed()
        ?: emptyList()

internal val BytecodePatchContext.nsfwAlertEmitMethodMatch by composingFirstMethodByStrings(
    "reddit://reddit/r/",
    "nsfwAlertDelegate",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Ljava/lang/Object;")
    name("emit")
    custom {
        indexOfHasBeenVisitedInstruction(this) >= 0
    }
}

fun indexOfHasBeenVisitedInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_VIRTUAL &&
                reference?.name == "getHasBeenVisited" &&
                reference.returnType == "Z"
    }

internal val BytecodePatchContext.nsfwAlertBuilderMethodMatch by composingFirstMethod {
    instructions(literal(nsfwDialogTitle))
    custom {
        definingClass.startsWith("Lcom/reddit/screen/nsfw")
    }
}

internal val BytecodePatchContext.redditAlertDialogsMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    custom {
        definingClass.startsWith("Lcom/reddit/screen/dialog/") &&
                indexOfSetBackgroundTintListInstruction(this) >= 0
    }
}

fun indexOfSetBackgroundTintListInstruction(method: Method) =
    method.indexOfFirstInstruction {
        opcode == Opcode.INVOKE_VIRTUAL &&
                getReference<MethodReference>()?.name == "setBackgroundTintList"
    }