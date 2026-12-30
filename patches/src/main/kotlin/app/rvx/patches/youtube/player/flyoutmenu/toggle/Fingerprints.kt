package app.rvx.patches.youtube.player.flyoutmenu.toggle

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.instructions
import app.revanced.patcher.invoke
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.firstMethodCompositeByStrings
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef

internal val BytecodePatchContext.additionalSettingsConfigMethodMatch by composingFirstMethod {
    returnType("Z")
    instructions(45412662L())
}

internal val BytecodePatchContext.cinematicLightingMethodMatch by composingFirstMethodByStrings("menu_item_cinematic_lighting") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Ljava/lang/Object;")
}

internal val BytecodePatchContext.pipMethodMatch by composingFirstMethodByStrings("menu_item_picture_in_picture") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
    custom {
        immutableClassDef.methods.count() > 5
    }
}

internal fun ClassDef.getPlaybackLoopInitMethodMatch() = firstMethodCompositeByStrings("menu_item_single_video_playback_loop") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("L")
}

internal val BytecodePatchContext.playbackLoopOnClickListenerMethodMatch by composingFirstMethodByStrings("menu_item_single_video_playback_loop") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("I", "Z")
}

internal val BytecodePatchContext.stableVolumeMethodMatch by composingFirstMethodByStrings("menu_item_stable_volume") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
    parameterTypes("Ljava/lang/Object;")
}
