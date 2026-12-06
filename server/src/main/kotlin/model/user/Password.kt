package model.user

import at.favre.lib.crypto.bcrypt.BCrypt
import java.security.MessageDigest
import java.util.Base64


/** A plaintext password that has passed the application's composition rules. */
class Password(private val value: String) {
    init {
        require(value.length > 8) { "Password must be above 8 characters" }
        require(value.any(Char::isUpperCase)) { "Must contain at least one uppercase letter" }
        require(value.any(Char::isLowerCase)) { "Must contain at least one lowercase letter" }
        require(value.any(Char::isDigit)) { "Must contain at least one number" }
        require(value.any { !it.isLetterOrDigit() }) { "Must contain at least one special character" }
        require(!Regex("(.)\\1{3,}").containsMatchIn(value)) {
            "Cannot contain more than 3 repeated characters"
        }
        require(
            !Regex("(?i)(0123|1234|2345|3456|4567|5678|6789|abcd|bcde|cdef)")
                .containsMatchIn(value)
        ) {
            "Cannot contain sequential characters"
        }
    }

    fun encode(): EncodedPassword {
        return EncodedPassword(BCrypt.withDefaults().hashToString(12, value.toCharArray()))
    }

    companion object {
        fun matches(value: String, encoded: EncodedPassword): Boolean =
            if (encoded.value.startsWith("\$2")) {
                BCrypt.verifyer().verify(value.toCharArray(), encoded.value).verified
            } else {
                val legacyHash = Base64.getUrlEncoder().withoutPadding().encodeToString(
                    MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
                )
                MessageDigest.isEqual(legacyHash.toByteArray(Charsets.UTF_8), encoded.value.toByteArray(Charsets.UTF_8))
            }
    }
}
