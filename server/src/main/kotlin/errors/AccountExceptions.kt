package errors

sealed class LoginException(msg: String): Error(msg)

//Login
class NameException(val msg: String): LoginException(msg)
class EmailException(val msg: String): LoginException(msg)
class PasswordException(val msg: String): LoginException(msg)
class InvalidTokenException(): LoginException("Token Invalido")
