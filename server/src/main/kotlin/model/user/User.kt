package model.user

data class User(
    val id: Int,
    val username: Name,
    val password: EncodedPassword,
    val token: Token?,
    val email: Email
)
