package app.rvx.patches.music.general.redirection

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.containsLiteralInstruction
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val BytecodePatchContext.notificationLikeButtonControllerMethodMatch by composingFirstMethodByStrings("com/google/android/apps/youtube/music/player/notification/NotificationLikeButtonController") {
    returnType("V")
    parameterTypes()
    name("<clinit>")
}

internal fun ClassDef.getNotificationLikeButtonOnClickListenerMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    custom {
        indexOfMapInstruction(this) >= 0
    }
}

internal fun indexOfMapInstruction(method: Method) =
    method.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_VIRTUAL &&
                reference?.parameterTypes?.size == 3 &&
                reference.parameterTypes[2].toString() == "Ljava/util/Map;"
    }

internal val BytecodePatchContext.dislikeButtonOnClickListenerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "Ljava/util/Map;")
    custom {
        val classDef = immutableClassDef
        val method = this
        if (classDef.fields.count() != 7) {
            return@custom false
        }
        if (classDef.methods.count() != 5) {
            return@custom false
        }
        val implementation = method.implementation
            ?: return@custom false
        val instructions = implementation.instructions
        val instructionCount = instructions.count()
        if (instructionCount < 50) {
            return@custom false
        }

        ((instructions.elementAt(0) as? ReferenceInstruction)?.reference as? FieldReference)?.name == "likeEndpoint"
    }
}

/**
 * 6.20 - 7.25
 */
internal val BytecodePatchContext.dislikeButtonOnClickListenerLegacyMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Landroid/view/View;")
    name("onClick")
    custom {
        (containsLiteralInstruction(53465L) || containsLiteralInstruction(
                    98173L
                ))
    }
}
