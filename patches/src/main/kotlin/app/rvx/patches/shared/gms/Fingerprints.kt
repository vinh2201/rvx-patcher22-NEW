package app.rvx.patches.shared.gms

import app.revanced.patcher.composingFirstMethod
import app.revanced.patcher.custom
import app.revanced.patcher.immutableClassDef
import app.revanced.patcher.opcodes
import app.revanced.patcher.parameterTypes
import app.revanced.patcher.patch.BytecodePatchContext
import app.revanced.patcher.returnType
import app.rvx.util.composingFirstMethodByStrings
import app.rvx.util.exactAccessFlags
import app.rvx.util.getReference
import app.rvx.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.MethodUtil

const val GET_GMS_CORE_VENDOR_GROUP_ID_METHOD_NAME = "getGmsCoreVendorGroupId"

internal val BytecodePatchContext.gmsCoreSupportMethodMatch by composingFirstMethod {
    custom {
        immutableClassDef.endsWith("GmsCoreSupport;")
    }
}

internal val BytecodePatchContext.castContextFetchMethodMatch by composingFirstMethodByStrings("Error fetching CastContext.")

internal val BytecodePatchContext.castDynamiteModuleMethodMatch by composingFirstMethodByStrings("com.google.android.gms.cast.framework.internal.CastDynamiteModuleImpl")

internal val BytecodePatchContext.castDynamiteModuleV2MethodMatch by composingFirstMethodByStrings("Failed to load module via V2: ")

internal val BytecodePatchContext.droidGuardSignatureMethodMatch by composingFirstMethodByStrings(
    "SHA-256",
    "Failed to verify signatures",
) {
    returnType("Z")
}

internal val BytecodePatchContext.gmsServiceBrokerMethodMatch by composingFirstMethodByStrings("mServiceBroker is null, client disconnected") {
    returnType("V")
}

internal val BytecodePatchContext.googlePlayUtilityMethodMatch by composingFirstMethodByStrings(
    "This should never happen.",
    "MetadataValueReader",
) {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("I")
    parameterTypes("L", "I")
}

internal val BytecodePatchContext.serviceCheckMethodMatch by composingFirstMethodByStrings("Google Play Services not available") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returnType("V")
    parameterTypes("L", "I")
}

internal val BytecodePatchContext.sslGuardMethodMatch by composingFirstMethodByStrings("Cannot initialize SslGuardSocketFactory will null") {
    exactAccessFlags(AccessFlags.PUBLIC, AccessFlags.FINAL)
    returnType("V")
}

internal val BytecodePatchContext.eCatcherMethodMatch by composingFirstMethodByStrings("ECatcher disabled: level: %s, category: %s, message: %s") {
    returnType("V")
    opcodes(
        Opcode.NEW_ARRAY,
    )
    custom {
        parameterTypes.contains("Ljava/util/function/Function;")
    }
}

internal val BytecodePatchContext.primesApiMethodMatch by composingFirstMethodByStrings("PrimesApiImpl.java") {
    returnType("V")
    custom {
        MethodUtil.isConstructor(this)
    }
}

internal val BytecodePatchContext.primesBackgroundInitializationMethodMatch by composingFirstMethod {
    opcodes(
        Opcode.NEW_INSTANCE,
    )
    custom {
        val method = this
        method.indexOfFirstInstruction {
            opcode == Opcode.CONST_STRING &&
                    getReference<StringReference>()
                        ?.string.toString()
                        .startsWith("Primes init triggered from background in package:")
        } >= 0
    }
}

internal val BytecodePatchContext.primesLifecycleEventMethodMatch by composingFirstMethod {
    exactAccessFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
    returnType("V")
    parameterTypes()
    opcodes(
        Opcode.NEW_INSTANCE,
    )
    custom {
        val method = this
        method.indexOfFirstInstruction {
            opcode == Opcode.CONST_STRING &&
                    getReference<StringReference>()
                        ?.string.toString()
                        .startsWith("Primes did not observe lifecycle events in the expected order.")
        } >= 0
    }
}

internal val BytecodePatchContext.primeMethodMatch by composingFirstMethodByStrings(
    "com.google.android.GoogleCamera",
    "com.android.vending",
)