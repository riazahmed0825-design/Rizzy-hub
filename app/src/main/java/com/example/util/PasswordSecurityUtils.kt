package com.example.util

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.Amber500
import com.example.ui.theme.Cyan500
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Rose500
import java.security.SecureRandom
import kotlin.math.log2
import kotlin.math.pow

enum class PasswordStrength(
    val label: String,
    val score: Int, // 1 to 5
    val color: Color,
    val crackTimeEstimate: String
) {
    EMPTY("No Password (Open)", 0, Color.Gray, "Instant (0 seconds)"),
    VERY_WEAK("Very Weak", 1, Rose500, "< 1 second"),
    WEAK("Weak", 2, Amber500, "A few minutes"),
    FAIR("Fair", 3, Indigo500, "Several months"),
    STRONG("Strong", 4, Cyan500, "100+ years"),
    VERY_STRONG("Very Strong", 5, Emerald500, "Centuries+")
}

data class PasswordAnalysis(
    val strength: PasswordStrength,
    val score: Int, // 0 to 100
    val entropyBits: Double,
    val length: Int,
    val hasUpper: Boolean,
    val hasLower: Boolean,
    val hasDigit: Boolean,
    val hasSymbol: Boolean,
    val tips: List<String>
)

object PasswordSecurityUtils {

    private val UPPERCASE = "ABCDEFGHJKLMNPQRSTUVWXYZ" // omitting easily confused chars if wanted, or full set
    private val UPPERCASE_FULL = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private val LOWERCASE_FULL = "abcdefghijklmnopqrstuvwxyz"
    private val DIGITS_FULL = "0123456789"
    private val SYMBOLS_FULL = "!@#$%^&*()_+-=[]{}|;:,.<>?"
    private val SECURE_RANDOM = SecureRandom()

    private val WORD_LIST = listOf(
        "falcon", "orbit", "quantum", "galaxy", "stellar", "beacon", "vector", "matrix",
        "shield", "cipher", "router", "signal", "radiant", "zenith", "aurora", "plasma",
        "summit", "timber", "canyon", "voyage", "comet", "nebula", "stride", "harbor"
    )

    fun analyzePassword(password: String): PasswordAnalysis {
        if (password.isEmpty()) {
            return PasswordAnalysis(
                strength = PasswordStrength.EMPTY,
                score = 0,
                entropyBits = 0.0,
                length = 0,
                hasUpper = false,
                hasLower = false,
                hasDigit = false,
                hasSymbol = false,
                tips = listOf("Network is open / unencrypted. Set a password for security.")
            )
        }

        val len = password.length
        val hasUpper = password.any { it.isUpperCase() }
        val hasLower = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }

        var poolSize = 0
        if (hasLower) poolSize += 26
        if (hasUpper) poolSize += 26
        if (hasDigit) poolSize += 10
        if (hasSymbol) poolSize += 32

        val entropy = if (poolSize > 0) len * log2(poolSize.toDouble()) else 0.0

        val tips = mutableListOf<String>()
        if (len < 10) tips.add("Wi-Fi passwords should ideally be 12+ characters long.")
        if (!hasUpper) tips.add("Add uppercase letters (A-Z).")
        if (!hasDigit) tips.add("Add digits (0-9).")
        if (!hasSymbol) tips.add("Add special symbols (!@#$%).")
        if (password.lowercase().contains("password") || password.contains("123456")) {
            tips.add("Contains common dictionary patterns!")
        }

        val strength = when {
            len < 6 -> PasswordStrength.VERY_WEAK
            entropy < 28 -> PasswordStrength.VERY_WEAK
            entropy < 45 -> PasswordStrength.WEAK
            entropy < 65 -> PasswordStrength.FAIR
            entropy < 85 -> PasswordStrength.STRONG
            else -> PasswordStrength.VERY_STRONG
        }

        val normalizedScore = (entropy.coerceIn(0.0, 100.0)).toInt()

        return PasswordAnalysis(
            strength = strength,
            score = normalizedScore,
            entropyBits = (entropy * 10).toInt() / 10.0,
            length = len,
            hasUpper = hasUpper,
            hasLower = hasLower,
            hasDigit = hasDigit,
            hasSymbol = hasSymbol,
            tips = tips
        )
    }

    fun generatePassword(
        length: Int = 16,
        includeUpper: Boolean = true,
        includeLower: Boolean = true,
        includeDigits: Boolean = true,
        includeSymbols: Boolean = true,
        avoidAmbiguous: Boolean = false
    ): String {
        var upperChars = UPPERCASE_FULL
        var lowerChars = LOWERCASE_FULL
        var digitChars = DIGITS_FULL
        var symbolChars = SYMBOLS_FULL

        if (avoidAmbiguous) {
            upperChars = "ABCDEFGHJKLMNPQRSTUVWXYZ" // no I, O
            lowerChars = "abcdefghijkmnopqrstuvwxyz" // no l
            digitChars = "23456789" // no 0, 1
            symbolChars = "!@#$%^&*+=-"
        }

        val pool = StringBuilder()
        val guaranteed = mutableListOf<Char>()

        if (includeUpper) {
            pool.append(upperChars)
            guaranteed.add(upperChars[SECURE_RANDOM.nextInt(upperChars.length)])
        }
        if (includeLower) {
            pool.append(lowerChars)
            guaranteed.add(lowerChars[SECURE_RANDOM.nextInt(lowerChars.length)])
        }
        if (includeDigits) {
            pool.append(digitChars)
            guaranteed.add(digitChars[SECURE_RANDOM.nextInt(digitChars.length)])
        }
        if (includeSymbols) {
            pool.append(symbolChars)
            guaranteed.add(symbolChars[SECURE_RANDOM.nextInt(symbolChars.length)])
        }

        if (pool.isEmpty()) {
            pool.append(LOWERCASE_FULL).append(DIGITS_FULL)
        }

        val characters = pool.toString()
        val result = ArrayList<Char>(length)
        result.addAll(guaranteed)

        while (result.size < length) {
            val char = characters[SECURE_RANDOM.nextInt(characters.length)]
            result.add(char)
        }

        // Shuffle
        result.shuffle(SECURE_RANDOM)
        return result.take(length).joinToString("")
    }

    fun generatePassphrase(wordCount: Int = 4, capitalize: Boolean = true, addNumberAndSymbol: Boolean = true): String {
        val selectedWords = (1..wordCount).map {
            val word = WORD_LIST[SECURE_RANDOM.nextInt(WORD_LIST.size)]
            if (capitalize) word.replaceFirstChar { it.uppercase() } else word
        }.toMutableList()

        if (addNumberAndSymbol) {
            val num = SECURE_RANDOM.nextInt(90) + 10
            val symbol = "!@#$%&"[SECURE_RANDOM.nextInt(6)]
            return selectedWords.joinToString("-") + "-$num$symbol"
        }
        return selectedWords.joinToString("-")
    }

    fun buildWifiQrString(
        ssid: String,
        password: String,
        securityType: String,
        isHidden: Boolean = false
    ): String {
        val authType = when {
            securityType.contains("WPA3", ignoreCase = true) -> "WPA"
            securityType.contains("WPA", ignoreCase = true) -> "WPA"
            securityType.contains("WEP", ignoreCase = true) -> "WEP"
            securityType.contains("Open", ignoreCase = true) || password.isEmpty() -> "nopass"
            else -> "WPA"
        }
        val escapedSsid = escapeWifiString(ssid)
        val escapedPassword = escapeWifiString(password)
        return "WIFI:T:$authType;S:$escapedSsid;P:$escapedPassword;H:${if (isHidden) "true" else "false"};;"
    }

    private fun escapeWifiString(input: String): String {
        return input.replace("\\", "\\\\")
            .replace(";", "\\;")
            .replace(",", "\\,")
            .replace(":", "\\:")
            .replace("\"", "\\\"")
    }
}
