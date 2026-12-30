package app.rvx.patches.youtube.player.comments

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.literal
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.patches.youtube.utils.resourceid.emojiPickerIcon
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

internal val BytecodePatchContext.shortsLiveStreamEmojiPickerOnClickListenerMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC)
    returnType("V")
    parameterTypes("L")
    instructions(126326492L())
}

internal val BytecodePatchContext.shortsLiveStreamEmojiPickerOpacityMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PROTECTED, AccessFlags.FINAL)
    returnType("Landroid/widget/ImageView;")
    parameterTypes()
    instructions(literal(emojiPickerIcon))
}