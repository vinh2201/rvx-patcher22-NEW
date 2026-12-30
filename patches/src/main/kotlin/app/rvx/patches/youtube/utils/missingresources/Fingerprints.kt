package app.rvx.patches.youtube.utils.missingresources

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

internal val BytecodePatchContext.navigationBarGetDrawableMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("Landroid/graphics/drawable/Drawable;")
    parameterTypes("Landroid/content/Context;", "I")
    custom {
        name == "Y"
        // && immutableClassDef.type == "Lzv;"
    }
}
