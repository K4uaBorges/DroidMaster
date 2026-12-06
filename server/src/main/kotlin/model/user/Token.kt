package model.user

import model.user.UserDomain.Companion.DEFAULT_TTL_MILLIS
import java.security.SecureRandom
import java.util.Base64

/** A random token that is valid for a limited time. */
data class Token(
    val ttlMillis: Long = DEFAULT_TTL_MILLIS,
    private val issuedAtMillis: Long = System.currentTimeMillis()
) {
    init {
        require(ttlMillis > 0) { "Token TTL must be greater than zero" }
    }

    fun tokenValidate(): ValidTokenInformation =
        if (System.currentTimeMillis() >= issuedAtMillis &&
            System.currentTimeMillis() - issuedAtMillis < ttlMillis
            ) {
            ValidTokenInformation.Valid(this)
        } else {
            ValidTokenInformation.Invalid
        }
}
