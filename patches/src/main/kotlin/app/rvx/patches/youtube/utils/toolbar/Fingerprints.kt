package app.rvx.patches.youtube.utils.toolbar

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.name
import app.revanced.patcher.patch.BytecodePatchContext
import app.rvx.patches.youtube.utils.extension.Constants.UTILS_PATH
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

internal val BytecodePatchContext.toolBarPatchMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.STATIC)
    name("hookToolBar")
    custom {
        definingClass == "$UTILS_PATH/ToolBarPatch;"
    }
}


