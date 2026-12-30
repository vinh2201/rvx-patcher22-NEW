package app.rvx.patches.youtube.player.hapticfeedback

import app.rvx.util.indexOfMatchedString
import app.revanced.patcher.CompositeMatch
import app.revanced.patcher.extensions.addInstructionsWithLabels
import app.revanced.patcher.extensions.getInstruction
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patcher.extensions.ExternalLabel
import app.rvx.patches.youtube.utils.compatibility.Constants.COMPATIBLE_VERSIONS
import app.rvx.patches.youtube.utils.compatibility.Constants.YOUTUBE_PACKAGE_NAME
import app.rvx.patches.youtube.utils.extension.Constants.PLAYER_CLASS_DESCRIPTOR
import app.rvx.patches.youtube.utils.patch.PatchList.DISABLE_HAPTIC_FEEDBACK
import app.rvx.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.rvx.patches.youtube.utils.settings.settingsPatch
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val hapticFeedbackPatch = bytecodePatch(
    DISABLE_HAPTIC_FEEDBACK.displayTitle,
    DISABLE_HAPTIC_FEEDBACK.summary,
) {
    compatibleWith(YOUTUBE_PACKAGE_NAME(*COMPATIBLE_VERSIONS))

    dependsOn(settingsPatch)

    apply {
        fun CompositeMatch.hookHapticFeedback(methodName: String, matchedString: String) =
            let {
                it.method.apply {
                    var index = 0
                    var register = 0

                    if (name == "run") {
                        val stringIndex = indexOfMatchedString(matchedString)
                        index = indexOfFirstInstructionReversedOrThrow(stringIndex) {
                            opcode == Opcode.SGET &&
                                    getReference<FieldReference>()?.toString() == "Landroid/os/Build${'$'}VERSION;->SDK_INT:I"
                        }
                        register = getInstruction<OneRegisterInstruction>(index).registerA
                    }

                    addInstructionsWithLabels(
                        index, """
                        invoke-static {}, $PLAYER_CLASS_DESCRIPTOR->$methodName()Z
                        move-result v$register
                        if-eqz v$register, :vibrate
                        return-void
                        """, ExternalLabel("vibrate", getInstruction(index))
                    )
                }
            }

        arrayOf(
            Triple(seekHapticsMethodMatch, "disableSeekVibrate", "Failed to easy seek haptics vibrate."),
            Triple(seekUndoHapticsMethodMatch, "disableSeekUndoVibrate", "Failed to execute seek undo haptics vibrate."),
            Triple(scrubbingHapticsMethodMatch, "disableScrubbingVibrate", "Failed to haptics vibrate for fine scrubbing."),
            Triple(markerHapticsMethodMatch, "disableChapterVibrate", "Failed to execute markers haptics vibrate."),
            Triple(zoomHapticsMethodMatch, "disableZoomVibrate", "Failed to haptics vibrate for video zoom")
        ).forEach { (match, methodName, matchedString) ->
            match.hookHapticFeedback(methodName, matchedString)
        }

        // region add settings

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: PLAYER",
                "SETTINGS: DISABLE_HAPTIC_FEEDBACK"
            ),
            DISABLE_HAPTIC_FEEDBACK
        )

        // endregion

    }
}
