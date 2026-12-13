package com.example.security

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import android.os.SystemClock
import android.provider.Settings
import com.example.firebase.KeyTier
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class SecurityPosture(
  val deviceId: String,
  val deviceModel: String,
  val manufacturer: String,
  val androidVersion: String,
  val appSignatureSha256: String,
  val debuggerAttached: Boolean,
  val hookFrameworkDetected: Boolean,
  val tamperFlagged: Boolean,
  val tamperSummary: String,
)

object AppSecurityGuard {
  // SHA-256 hex digest of the global owner key; plaintext secret is never embedded in client code.
  private const val OWNER_KEY_SHA256 =
    "baeff8258e375fd8c56d70a98fb42e55c550ae422be6194a9f7369de50fb95e8"

  private const val KEY_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
  private val secureRandom = SecureRandom()

  private var failedKeyAttempts = 0
  private var lockoutUntilElapsedMs = 0L

  fun sha256Hex(input: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
  }

  fun ownerKeyDigest(): String = OWNER_KEY_SHA256

  fun isOwnerMasterKey(rawInput: String): Boolean {
    val candidate = rawInput.trim()
    if (candidate.isEmpty()) return false
    val candidateBytes = sha256Hex(candidate).toByteArray(Charsets.US_ASCII)
    val expectedBytes = OWNER_KEY_SHA256.toByteArray(Charsets.US_ASCII)
    return MessageDigest.isEqual(candidateBytes, expectedBytes)
  }

  private fun tierCode(tier: KeyTier): String = when (tier) {
    KeyTier.HOURS_12 -> "12H"
    KeyTier.HOURS_24 -> "24H"
    KeyTier.DAYS_3 -> "3D"
    KeyTier.DAYS_7 -> "7D"
    KeyTier.DAYS_15 -> "15D"
    KeyTier.DAYS_30 -> "30D"
    KeyTier.LIFETIME -> "LIFE"
  }

  private fun tierFromCode(code: String): KeyTier? = when (code.uppercase()) {
    "12H" -> KeyTier.HOURS_12
    "24H" -> KeyTier.HOURS_24
    "3D" -> KeyTier.DAYS_3
    "7D" -> KeyTier.DAYS_7
    "15D" -> KeyTier.DAYS_15
    "30D" -> KeyTier.DAYS_30
    "LIFE" -> KeyTier.LIFETIME
    else -> null
  }

  fun hashAccessKey(rawKey: String): String =
    sha256Hex(rawKey.trim().uppercase())

  fun maskKeyHint(rawKey: String): String {
    val clean = rawKey.trim().uppercase()
    val parts = clean.split("-")
    return if (parts.size >= 4) {
      "${parts[0]}-${parts[1]}-••••-${parts.last().takeLast(4)}"
    } else {
      "KEY-••••-${clean.takeLast(4)}"
    }.take(32)
  }

  private fun computePortableSignature(tierCode: String, nonce: String): String {
    val mac = Mac.getInstance("HmacSHA256")
    val secretSeed = "${OWNER_KEY_SHA256}:ken-portable-license-v1".toByteArray(Charsets.UTF_8)
    mac.init(SecretKeySpec(secretSeed, "HmacSHA256"))
    val digest = mac.doFinal("$tierCode|$nonce".toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02X".format(it) }.take(6)
  }

  /**
   * Generates a globally portable, cryptographically signed access key:
   * KEN-<TIER>-<NONCE4>-<HMAC6>. Hashed with SHA-256 before database persistence.
   */
  fun generatePortableKey(tier: KeyTier): String {
    val code = tierCode(tier)
    val nonce = buildString {
      repeat(4) { append(KEY_ALPHABET[secureRandom.nextInt(KEY_ALPHABET.length)]) }
    }
    val sig = computePortableSignature(code, nonce)
    return "KEN-$code-$nonce-$sig"
  }

  fun verifyPortableKey(rawInput: String): KeyTier? {
    val parts = rawInput.trim().uppercase().split("-")
    if (parts.size != 4 || parts[0] != "KEN") return null
    val tier = tierFromCode(parts[1]) ?: return null
    val nonce = parts[2]
    val sig = parts[3]
    if (nonce.length != 4 || sig.length != 6) return null
    val expectedSig = computePortableSignature(parts[1], nonce)
    val sigBytes = sig.toByteArray(Charsets.US_ASCII)
    val expectedBytes = expectedSig.toByteArray(Charsets.US_ASCII)
    return if (MessageDigest.isEqual(sigBytes, expectedBytes)) tier else null
  }

  fun remainingLockoutSeconds(): Int {
    val now = SystemClock.elapsedRealtime()
    return if (now < lockoutUntilElapsedMs) {
      ((lockoutUntilElapsedMs - now) / 1000L).toInt().coerceAtLeast(1)
    } else {
      0
    }
  }

  /** Returns true when brute-force threshold is crossed so caller logs a security event. */
  fun recordFailedKeyAttempt(): Boolean {
    failedKeyAttempts += 1
    return if (failedKeyAttempts >= 5) {
      lockoutUntilElapsedMs = SystemClock.elapsedRealtime() + 30_000L
      failedKeyAttempts = 0
      true
    } else {
      false
    }
  }

  fun resetKeyFailures() {
    failedKeyAttempts = 0
    lockoutUntilElapsedMs = 0L
  }

  @SuppressLint("HardwareIds")
  fun resolveSafeDeviceId(context: Context): String {
    val rawAndroidId = runCatching {
      Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }.getOrNull().orEmpty()
    val seed = if (rawAndroidId.isNotBlank()) {
      rawAndroidId
    } else {
      "${Build.MANUFACTURER}_${Build.MODEL}_${Build.BOARD}"
    }
    val sanitized = seed.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(48)
    return if (sanitized.length >= 4) "dev_$sanitized" else "dev_${sha256Hex(seed).take(16)}"
  }

  @Suppress("DEPRECATION")
  fun readAppSigningSha256(context: Context): String {
    return runCatching {
      val pm = context.packageManager
      val pkgName = context.packageName
      val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val info = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNING_CERTIFICATES)
        val signingInfo = info.signingInfo
        if (signingInfo?.hasMultipleSigners() == true) {
          signingInfo.apkContentsSigners
        } else {
          signingInfo?.signingCertificateHistory
        }
      } else {
        pm.getPackageInfo(pkgName, PackageManager.GET_SIGNATURES).signatures
      }
      val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return@runCatching "unsigned"
      val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
      digest.joinToString("") { "%02x".format(it) }.take(64)
    }.getOrDefault("unavailable")
  }

  private fun readTracerPid(): Int {
    return runCatching {
      File("/proc/self/status").useLines { lines ->
        lines.firstOrNull { it.startsWith("TracerPid:") }
          ?.substringAfter("TracerPid:")
          ?.trim()
          ?.toIntOrNull() ?: 0
      }
    }.getOrDefault(0)
  }

  private fun detectHooksOrFrida(): String? {
    val hookClasses = listOf(
      "de.robv.android.xposed.XposedBridge",
      "de.robv.android.xposed.XposedHelpers",
      "com.saurik.substrate.MS",
    )
    for (cls in hookClasses) {
      val present = runCatching { Class.forName(cls) }.isSuccess
      if (present) return "Hook framework loaded ($cls)"
    }
    val suspiciousMap = runCatching {
      File("/proc/self/maps").useLines { lines ->
        lines.firstOrNull { line ->
          val lower = line.lowercase()
          lower.contains("frida") ||
            lower.contains("xposed") ||
            lower.contains("substrate") ||
            lower.contains("lsposed")
        }
      }
    }.getOrNull()
    if (!suspiciousMap.isNullOrBlank()) {
      return "Suspicious memory mapping detected"
    }
    return null
  }

  fun inspectSecurityPosture(context: Context): SecurityPosture {
    val deviceId = resolveSafeDeviceId(context)
    val model = "${Build.BRAND} ${Build.MODEL}".trim().ifBlank { "Android Device" }.take(120)
    val manufacturer = Build.MANUFACTURER.orEmpty().ifBlank { "Unknown" }.take(60)
    val androidVersion = (Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT.toString()).take(30)
    val sigHash = readAppSigningSha256(context)

    val debuggerAttached = Debug.isDebuggerConnected() || Debug.waitingForDebugger() || readTracerPid() > 0
    val hookReason = detectHooksOrFrida()
    val debuggableFlag = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    val issues = buildList {
      if (debuggerAttached) add("Debugger / TracerPid attached")
      if (hookReason != null) add(hookReason)
      if (sigHash == "unsigned" || sigHash == "unavailable") add("Missing APK signature")
    }
    val tamperFlagged = debuggerAttached || hookReason != null || sigHash == "unsigned"
    val summary = when {
      issues.isNotEmpty() -> issues.joinToString("; ")
      debuggableFlag -> "Verified debug build (no hooks or debugger attached)"
      else -> "Verified release integrity"
    }.take(280)

    return SecurityPosture(
      deviceId = deviceId,
      deviceModel = model,
      manufacturer = manufacturer,
      androidVersion = androidVersion,
      appSignatureSha256 = sigHash,
      debuggerAttached = debuggerAttached,
      hookFrameworkDetected = hookReason != null,
      tamperFlagged = tamperFlagged,
      tamperSummary = summary,
    )
  }
}
