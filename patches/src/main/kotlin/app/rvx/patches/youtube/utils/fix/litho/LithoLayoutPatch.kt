package app.rvx.patches.youtube.utils.fix.litho

import app.revanced.com.android.tools.smali.dexlib2.mutable.MutableMethod
import app.revanced.patcher.extensions.addInstruction
import app.revanced.patcher.extensions.getInstruction
import app.revanced.patcher.patch.bytecodePatch
import app.rvx.patches.shared.mainactivity.injectOnBackPressedMethodCall
import app.rvx.patches.youtube.utils.extension.Constants.UTILS_PATH
import app.rvx.patches.youtube.utils.scrollTopParentMethodMatch
import app.rvx.util.getWalkerMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_DOUBLE_BACK_TO_CLOSE_CLASS_DESCRIPTOR =
    "$UTILS_PATH/DoubleBackToClosePatch;"

val lithoLayoutPatch = bytecodePatch(
    description = "lithoLayoutPatch"
) {
    apply {

        // region patch double back to close

        fun MutableMethod.injectScrollView(
            index: Int,
            descriptor: String
        ) = addInstruction(
            index,
            "invoke-static {}, $EXTENSION_DOUBLE_BACK_TO_CLOSE_CLASS_DESCRIPTOR->$descriptor()V"
        )

        // Hook onBackPressed method inside MainActivity (WatchWhileActivity)
        injectOnBackPressedMethodCall(
            EXTENSION_DOUBLE_BACK_TO_CLOSE_CLASS_DESCRIPTOR,
            "closeActivityOnBackPressed"
        )

        // Inject the methods which start of ScrollView
        scrollPositionMethodMatch.let {
            val walkerMethod =
                it.getWalkerMethod(it[0] + 1)
            val insertIndex = walkerMethod.implementation!!.instructions.size - 1 - 1

            walkerMethod.injectScrollView(insertIndex, "onStartScrollView")
        }

        // Inject the methods which stop of ScrollView
        scrollTopParentMethodMatch.immutableClassDef.getScrollTopMethodMatch().let {
            val insertIndex = it[-1]

            it.method.injectScrollView(insertIndex, "onStopScrollView")
        }

        // endregion

        // region fix swipe to refresh

        swipeRefreshLayoutMethodMatch.let {
            it.method.apply {
                val insertIndex = it[-1]
                val register = getInstruction<OneRegisterInstruction>(insertIndex).registerA

                addInstruction(
                    insertIndex,
                    "const/4 v$register, 0x0"
                )
            }
        }

        // endregion

    }
}
