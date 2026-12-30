package app.rvx.patches.youtube.shorts.startupshortsreset

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * YouTube v18.15.40+
 */
internal val BytecodePatchContext.userWasInShortsConfigMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Z")
    instructions(45358360L())
}

/**
 * ~ YouTube 19.50.42
 */
internal val BytecodePatchContext.userWasInShortsMethodMatch by composingFirstMethodByStrings("Failed to read user_was_in_shorts proto after successful warmup") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Ljava/lang/Object;")
}

/**
 * YouTube 20.02.08 ~
 */
internal val BytecodePatchContext.userWasInShortsAlternativeMethodMatch by composingFirstMethodByStrings("userIsInShorts: ") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Ljava/lang/Object;")
}