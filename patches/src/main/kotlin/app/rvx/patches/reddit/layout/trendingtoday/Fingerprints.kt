package app.rvx.patches.reddit.layout.trendingtoday

import app.revanced.patcher.custom
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.opcodes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import com.android.tools.smali.dexlib2.Opcode

internal val BytecodePatchContext.trendingTodayTitleMethodMatch by composingFirstMethodByStrings("trending_today_title") {
    opcodes(
        Opcode.AND_INT_LIT8,
    )
    custom {
        immutableClassDef.type.startsWith("Lcom/reddit/typeahead/ui/zerostate/composables")
    }
}

internal val BytecodePatchContext.trendingTodayItemMethodMatch by composingFirstMethodByStrings("search_trending_item") {
    returnType("V")
    custom {
        immutableClassDef.type.startsWith("Lcom/reddit/typeahead/ui/zerostate/composables")
    }
}
