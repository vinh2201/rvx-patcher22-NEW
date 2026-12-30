package app.rvx.patches.youtube.general.signintotvpopup

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.mdxSeamlessTVSignInDrawerFragmentTitle
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

internal val BytecodePatchContext.signInToTvPopupMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(literal(mdxSeamlessTVSignInDrawerFragmentTitle))
    custom {
        parameterTypes.firstOrNull() == "Ljava/lang/String;"
    }
}
