package app.rvx.patches.music.utils.fix.fileprovider

import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings


internal val BytecodePatchContext.fileProviderResolverMethodMatch by composingFirstMethodByStrings(
    "android.support.FILE_PROVIDER_PATHS",
    "Name must not be empty",
) {
    returnType("L")
}