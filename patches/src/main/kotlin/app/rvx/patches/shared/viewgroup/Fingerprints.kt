package app.rvx.patches.shared.viewgroup

import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef

internal fun ClassDef.getViewGroupMarginMethodMatch() = firstMethodComposite {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("V")
    parameterTypes("Landroid/view/View;", "I", "I")
}

internal val BytecodePatchContext.viewGroupMarginParentMethodMatch by composingFirstMethodByStrings("SafeLayoutParams") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Landroid/view/ViewGroup${'$'}LayoutParams;")
    parameterTypes("Ljava/lang/Class;", "Landroid/view/ViewGroup${'$'}LayoutParams;")
}
