package app.rvx.patches.youtube.utils.mainactivity

import app.revanced.patcher.patch.BytecodePatchContext
import app.rvx.patches.shared.mainactivity.baseMainActivityResolvePatch

val mainActivityResolvePatch = baseMainActivityResolvePatch(BytecodePatchContext::mainActivityMethodMatch)
