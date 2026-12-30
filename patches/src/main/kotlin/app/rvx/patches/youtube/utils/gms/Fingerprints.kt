package app.rvx.patches.youtube.utils.gms

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.icOfflineNoContentUpsideDown
import app.rvx.patches.youtube.utils.resourceid.offlineNoContentBodyTextNotOfflineEligible
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

internal val BytecodePatchContext.specificNetworkErrorViewControllerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    instructions(literal(icOfflineNoContentUpsideDown))
    instructions(literal(offlineNoContentBodyTextNotOfflineEligible))
}

// It's not clear if this second class is ever used and it may be dead code,
// but it the layout image / text is identical to the network error fingerprint above.
internal val BytecodePatchContext.loadingFrameLayoutControllerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    instructions(literal(icOfflineNoContentUpsideDown))
    instructions(literal(offlineNoContentBodyTextNotOfflineEligible))
}
