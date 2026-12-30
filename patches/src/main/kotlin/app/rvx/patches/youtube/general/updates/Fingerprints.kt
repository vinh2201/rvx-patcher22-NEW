package app.rvx.patches.youtube.general.updates

import app.revanced.patcher.custom
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.or
import com.android.tools.smali.dexlib2.AccessFlags

internal val BytecodePatchContext.cronetHeaderMethodMatch by composingFirstMethodByStrings("Accept-Encoding") {
    // In YouTube 19.16.39 or earlier, there are two methods with almost the same structure.
    // Check the fields of the class to identify them correctly.
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    parameterTypes("Ljava/lang/String;", "Ljava/lang/String;")
    custom {
        val classDef = immutableClassDef
        classDef.fields.find { it.type == "J" } != null
    }
}
