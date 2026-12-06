package model.user

import errors.EmailException
import errors.NameException
import errors.PasswordException
import java.security.SecureRandom
import java.util.Base64

class UserDomain {

    fun isValidMail(value: String) {
        require(value.length in 3..254) {
            "Email must be between 3 and 254 characters"
        }

        require(
            Regex("^[\\p{L}0-9._%+-]+@[\\p{L}0-9.-]+\\.[\\p{L}]{2,}$")
                .matches(value)
        ) {
            "Invalid email format"
        }
    }

    fun mailOf(value: String): Email =
        try {
            isValidMail(value)
            Email(value)
        } catch (e: IllegalArgumentException) {
            throw EmailException("${e.message}")
        }

    fun isValidName(name: String, nickname: String) {
        require(name.length in 2..30 && nickname.length in 2..30) {
            "Must be between 2 and 30 characters"
        }

        require(
            Regex("^\\p{L}+$").matches(name) &&
                    Regex("^\\p{L}+$").matches(nickname)
        ) {
            "Must contain only alphabetic letters"
        }
    }

    fun nameOf(name: String, nickname: String): Name =
        try {
            isValidName(name, nickname)
            Name(name, nickname)
        } catch (e: IllegalArgumentException) {
            throw NameException("${e.message}")
        }

    fun isValidPassword(value: String) {
        try {
            Password(value)
        } catch (e: IllegalArgumentException) {
            throw PasswordException("${e.message}")
        }
    }

    fun encodingPassword(value: String): EncodedPassword {
        try {
            return Password(value).encode()
        } catch (e: IllegalArgumentException) {
            throw PasswordException("${e.message}")
        }
    }

    fun tokenGenerateValue(): String {
        val bytes = ByteArray(TOKEN_BYTES).also(secureRandom::nextBytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    fun isValidToken(token: Token) = token.tokenValidate()

    private fun generateValue(): String {
        val bytes = ByteArray(TOKEN_BYTES).also(secureRandom::nextBytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }
    companion object {
        const val DEFAULT_TTL_MILLIS = 60 * 60 * 1000L
        private const val TOKEN_BYTES = 32
        private val secureRandom = SecureRandom()

    }
}
