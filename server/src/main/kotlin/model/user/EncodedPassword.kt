package model.user

/** A stored SHA-256 password hash. The hash is compared by the persistence layer. */
data class EncodedPassword(val value: String)