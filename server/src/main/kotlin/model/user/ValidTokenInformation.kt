package model.user

sealed class ValidTokenInformation {
    data class Valid(val token: Token) : ValidTokenInformation()
    data object Invalid : ValidTokenInformation()
}
