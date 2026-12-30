package app.rvx.patches.reddit.layout.communities

import app.revanced.patcher.custom
import app.revanced.patcher.name
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.firstMethodCompositeByStrings
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef

internal fun ClassDef.getCommunityRecommendationSectionMethodMatch() = firstMethodCompositeByStrings("feedContext") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
}

internal val BytecodePatchContext.communityRecommendationSectionParentMethodMatch by composingFirstMethodByStrings("community_recomendation_section_") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("Ljava/lang/String;")
    parameterTypes()
    name("key")
    custom {
        definingClass.startsWith("Lcom/reddit/onboardingfeedscomponents/communityrecommendation/impl/")
    }
}