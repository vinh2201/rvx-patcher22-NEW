package app.rvx.patches.music.account.components

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.firstMethodComposite
import app.revanced.patcher.instructions
import app.revanced.patcher.literal
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.music.utils.resourceid.accountSwitcherAccessibility
import app.rvx.patches.music.utils.resourceid.channelHandle
import app.rvx.patches.music.utils.resourceid.menuEntry
import app.rvx.patches.music.utils.resourceid.namesInactiveAccountThumbnailSize
import app.rvx.patches.music.utils.resourceid.tosFooter
import com.android.tools.smali.dexlib2.iface.ClassDef

internal val BytecodePatchContext.accountSwitcherAccessibilityLabelMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("L", "Ljava/lang/Object;")
    instructions(literal(accountSwitcherAccessibility))
}

internal fun ClassDef.getChannelHandleMethodMatch() = firstMethodComposite {
    returnType("V")
    instructions(literal(channelHandle))
}

internal val BytecodePatchContext.menuEntryMethodMatch by composingFirstMethod {
    returnType("V")
    instructions(literal(menuEntry))
}

internal val BytecodePatchContext.namesInactiveAccountThumbnailSizeMethodMatch by composingFirstMethod {
    returnType("V")
    parameterTypes("L", "Ljava/lang/Object;")
    instructions(literal(namesInactiveAccountThumbnailSize))
}

internal val BytecodePatchContext.termsOfServiceMethodMatch by composingFirstMethod {
    returnType("Landroid/view/View;")
    instructions(literal(tosFooter))
}
