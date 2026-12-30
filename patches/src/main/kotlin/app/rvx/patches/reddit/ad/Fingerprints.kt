package app.rvx.patches.reddit.ad

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.definingClass
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val BytecodePatchContext.adPostMethodMatch by composingFirstMethodByStrings(
    "children",
    "uxExperiences",
) {
    // "children" are present throughout multiple versions
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returnType("V")
    opcodes(
        Opcode.INVOKE_DIRECT,
        Opcode.IPUT_OBJECT,
    )
    definingClass("/Listing;")
}

internal val BytecodePatchContext.commentAdCommentScreenAdViewMethodMatch by composingFirstMethodByStrings("ad") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    definingClass("/CommentScreenAdView;")
}

internal val BytecodePatchContext.commentAdDetailListHeaderViewMethodMatch by composingFirstMethodByStrings("ad") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    definingClass("/DetailListHeaderView;")
}

internal val BytecodePatchContext.commentsViewModelMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L", "Z", "L", "I")
    custom {
        val classDef = immutableClassDef
        val method = this
        classDef.superclass == "Lcom/reddit/screen/presentation/CompositionViewModel;" &&
                method.indexOfFirstInstruction {
                    opcode == Opcode.NEW_INSTANCE &&
                            getReference<TypeReference>()?.type?.startsWith("Lcom/reddit/postdetail/comment/refactor/CommentsViewModel\$LoadAdsSeparately\$") == true
                } >= 0
    }
}

internal val BytecodePatchContext.newAdPostMethodMatch by composingFirstMethodByStrings(
    "feedElement",
    "android_feed_freeform_render_variant",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    custom {
        indexOfAddArrayListInstruction(this) >= 0
    }
}

internal val BytecodePatchContext.newAdPostLegacyMethodMatch by composingFirstMethodByStrings(
    "chain",
    "feedElement",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("L")
    opcodes(
        Opcode.INVOKE_VIRTUAL,
    )
    custom {
        immutableClassDef.sourceFile == "AdElementConverter.kt" &&
                indexOfAddArrayListInstruction(this) >= 0
    }
}

internal fun indexOfAddArrayListInstruction(method: Method, index: Int = 0) =
    method.indexOfFirstInstruction(index) {
        getReference<MethodReference>()?.toString() == "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z"
    }

