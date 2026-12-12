package errors

sealed class Error(msg : String) : Exception(msg)

sealed class ApiException(msg: String): Error(msg)

//Api
class GeminiHttpException(val statusCode: Int) : ApiException("Gemini HTTP $statusCode")
class GeminiEmptyResponseException : ApiException("O Gemini não devolveu uma resposta de texto.")
class MissingApiKeyException : ApiException("Chave Api Invalida")
class OfflineException : ApiException("Utilizador sem internet")

class GeminiIncompleteResponseException(
    val finishReason: String?
) : ApiException("Resposta Gemini incompleta.")


