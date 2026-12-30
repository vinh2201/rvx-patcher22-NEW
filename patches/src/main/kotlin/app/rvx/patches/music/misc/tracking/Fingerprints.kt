package app.rvx.patches.music.misc.tracking

import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings


/**
 * Sharing panel of Lyrics
 */
internal val BytecodePatchContext.imageShareLinkFormatterMethodMatch by composingFirstMethodByStrings(
    "android.intent.extra.TEXT",
    "Image Uri is null.",
) {
    returnType("V")
}