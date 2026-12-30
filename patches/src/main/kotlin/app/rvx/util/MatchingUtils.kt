package app.rvx.util

import app.revanced.patcher.BytecodePatchContextDeclarativePredicateCompositeBuilder
import app.revanced.patcher.CompositeMatch
import app.revanced.patcher.DeclarativePredicateCompositeBuilder
import app.revanced.patcher.MutablePredicateList
import app.revanced.patcher.custom
import app.revanced.patcher.extensions.instructionsOrNull
import app.revanced.patcher.extensions.string
import app.revanced.patcher.firstImmutableMethodOrNull
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.predicate
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import kotlin.properties.ReadOnlyProperty

/*
 * Additions to the matching API of the patcher for matching rules it does not offer:
 * exact access flags, strings which may only be a part of a string constant and fuzzy opcode patterns.
 */

/**
 * The method must have exactly these access flags.
 * Unlike `accessFlags` of the patcher, additional flags on the method are not allowed.
 */
internal fun MutablePredicateList<Method>.exactAccessFlags(vararg flags: AccessFlags) {
    val expected = flags.fold(0) { acc, flag -> acc or flag.value }
    predicate { accessFlags == expected }
}

/**
 * Matches the opcodes like `opcodes` of the patcher, but allows `null` as a wildcard
 * and up to [threshold] mismatches.
 */
internal fun MutablePredicateList<Method>.fuzzyOpcodes(threshold: Int, vararg opcodes: Opcode?) {
    custom {
        val instructions = instructionsOrNull?.toList() ?: return@custom false

        (0..instructions.size - opcodes.size).any { start ->
            var mismatches = 0
            opcodes.indices.all { i ->
                val expected = opcodes[i]
                expected == null || instructions[start + i].opcode == expected || ++mismatches <= threshold
            }
        }
    }
}

/**
 * Every string must be contained in a string constant of the method.
 *
 * @param exactFirst If the first string must be equal to a string constant.
 */
private fun Method.containsStrings(strings: Array<out String>, exactFirst: Boolean): Boolean {
    val instructions = instructionsOrNull ?: return false
    val found = BooleanArray(strings.size)
    var remaining = strings.size

    for (instruction in instructions) {
        val value = instruction.string ?: continue

        for (i in strings.indices) {
            if (found[i]) continue
            if (if (exactFirst && i == 0) value == strings[i] else value.contains(strings[i])) {
                found[i] = true
                remaining--
            }
        }

        if (remaining == 0) return true
    }

    return false
}

/**
 * Methods whose string constant is equal to the first string are preferred and found through the string index.
 * Otherwise every string only has to be a part of a string constant.
 */
private fun BytecodePatchContext.matchByStrings(
    strings: Array<out String>,
    build: BytecodePatchContextDeclarativePredicateCompositeBuilder,
) = CompositeMatch(emptyArray(), { build() }) { _, predicate ->
    classDefs.methodsByString[strings.first()]?.firstOrNull {
        it.containsStrings(strings, true) && it.predicate()
    } ?: classDefs.firstImmutableMethodOrNull {
        containsStrings(strings, false) && predicate()
    }
}

/**
 * Like `composingFirstMethod` of the patcher, for strings which may only be a part of a string constant.
 */
internal fun composingFirstMethodByStrings(
    vararg strings: String,
    build: BytecodePatchContextDeclarativePredicateCompositeBuilder = {},
): ReadOnlyProperty<BytecodePatchContext, CompositeMatch> {
    val matches = HashMap<BytecodePatchContext, CompositeMatch>(1)

    return ReadOnlyProperty { context, _ ->
        matches.getOrPut(context) { context.matchByStrings(strings, build) }
    }
}

/**
 * Like `ClassDef.firstMethodComposite` of the patcher, for strings which may only be a part of a string constant.
 */
internal fun ClassDef.firstMethodCompositeByStrings(
    vararg strings: String,
    build: DeclarativePredicateCompositeBuilder = {},
) = CompositeMatch(emptyArray(), build) { _, predicate ->
    methods.firstOrNull { it.containsStrings(strings, true) && it.predicate() }
        ?: methods.firstOrNull { it.containsStrings(strings, false) && it.predicate() }
}

/**
 * Like `BytecodePatchContext.firstMethodComposite` of the patcher, for strings which may only be a part of
 * a string constant.
 */
internal fun BytecodePatchContext.firstMethodCompositeByStrings(
    vararg strings: String,
    build: BytecodePatchContextDeclarativePredicateCompositeBuilder = {},
) = matchByStrings(strings, build)

/**
 * @return The index of the instruction which made [string] match this method:
 * the first string constant equal to it, otherwise the first one containing it.
 */
internal fun Method.indexOfMatchedString(string: String): Int {
    val instructions = instructionsOrNull?.toList().orEmpty()

    return instructions.indexOfFirst { it.string == string }.takeIf { it >= 0 }
        ?: instructions.indexOfFirst { it.string?.contains(string) == true }
}
