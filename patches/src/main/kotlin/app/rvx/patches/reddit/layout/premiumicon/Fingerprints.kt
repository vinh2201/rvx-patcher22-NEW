package app.rvx.patches.reddit.layout.premiumicon

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.definingClass
import app.revanced.patcher.name
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType


internal val BytecodePatchContext.premiumIconMethodMatch by composingFirstMethod {
    returnType("Z")
    definingClass("Lcom/reddit/domain/model/MyAccount;")
    name("isPremiumSubscriber")
}
