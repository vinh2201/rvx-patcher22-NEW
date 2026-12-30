package app.rvx.patches.shared.webview

import app.revanced.patcher.firstMethod
import app.revanced.patcher.firstClassDef
import app.revanced.patcher.CompositeMatch
import app.revanced.patcher.extensions.addInstructionsWithLabels
import app.revanced.patcher.patch.BytecodePatchBuilder
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patcher.patch.resourcePatch
import app.rvx.patches.shared.extension.Constants.EXTENSION_PATCH_STATUS_CLASS_DESCRIPTOR
import app.rvx.util.ResourceGroup
import app.rvx.util.className
import app.rvx.util.copyResources
import app.rvx.util.findFreeRegister
import app.rvx.util.hookClassHierarchy
import app.rvx.util.indexOfFirstInstruction
import app.rvx.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.util.MethodUtil

private val webViewResourcePatch = resourcePatch(
    description = "webViewResourcePatch"
) {
    apply {
        arrayOf(
            ResourceGroup(
                "layout",
                "revanced_webview.xml",
            ),
            ResourceGroup(
                "menu",
                "revanced_webview_menu.xml",
            )
        ).forEach { resourceGroup ->
            copyResources("shared/webview", resourceGroup)
        }
    }
}

fun webViewPatch(
    block: BytecodePatchBuilder.() -> Unit = {},
    targetActivityOnCreateMethodMatch: BytecodePatchContext.() -> CompositeMatch,
    executeBlock: BytecodePatchContext.() -> Unit = {},
) = bytecodePatch(
    description = "webViewPatch",
) {
    block()

    dependsOn(webViewResourcePatch)

    apply {
        val hostActivityClass = webViewHostActivityOnCreateMethodMatch.classDef
        val targetActivityClass = targetActivityOnCreateMethodMatch().classDef

        hookClassHierarchy(
            hostActivityClass,
            targetActivityClass
        )

        targetActivityClass.methods.forEach { method ->
            method.apply {
                if (!MethodUtil.isConstructor(method) && returnType == "V") {
                    val insertIndex =
                        indexOfFirstInstruction(Opcode.INVOKE_SUPER) + 1
                    if (insertIndex > 0) {
                        val freeRegister = findFreeRegister(insertIndex)

                        addInstructionsWithLabels(
                            insertIndex, """
                                invoke-virtual {p0}, ${hostActivityClass.type}->isInitialized()Z
                                move-result v$freeRegister
                                if-eqz v$freeRegister, :ignore
                                return-void
                                :ignore
                                nop
                                """
                        )
                    }
                }
            }
        }

        val targetActivityClassName = targetActivityClass.type.className
        firstClassDef(EXTENSION_PATCH_STATUS_CLASS_DESCRIPTOR).firstMethod {
            name == "WebViewActivityClass"
        }.returnEarly(targetActivityClassName)

        executeBlock()
    }
}