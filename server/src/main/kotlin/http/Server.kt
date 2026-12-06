package http

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.ContentTransformationException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.plugins.statuspages.exception
import io.ktor.server.response.respond
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jdbi.v3.core.Jdbi
import service.UserService
import storage.sql.server.PostgresTransactionManager

fun main() {
    val databaseUrl = requiredEnv("DATABASE_URL")
    val databaseUser = requiredEnv("DATABASE_USER")
    val databasePassword = requiredEnv("DATABASE_PASSWORD")
    val jwtSecret = requiredEnv("JWT_SECRET")
    require(jwtSecret.toByteArray().size >= 32) { "JWT_SECRET must be at least 32 bytes." }
    val issuer = System.getenv("JWT_ISSUER") ?: "droidmaster-api"
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080

    val jdbi = Jdbi.create(databaseUrl, databaseUser, databasePassword)
    val schema = checkNotNull(object {}.javaClass.getResource("/db/create_schema.sql")) {
        "Database schema resource is missing."
    }.readText()
    jdbi.useHandle<Exception> { handle ->
        schema.split(';').map(String::trim).filter(String::isNotEmpty).forEach(handle::execute)
    }

    val userService = UserService(PostgresTransactionManager(jdbi))
    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        configureServer(userService, issuer, jwtSecret)
    }.start(wait = true)
}

fun Application.configureServer(userService: UserService, jwtIssuer: String, jwtSecret: String) {
    install(io.ktor.server.plugins.contentnegotiation.ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    install(StatusPages) {
        exception<IllegalArgumentException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(cause.message ?: "Pedido inválido"))
        }
        exception<ContentTransformationException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("Corpo JSON inválido"))
        }
        exception<java.sql.SQLException> { call, cause ->
            if (cause.sqlState == "23505") {
                call.respond(HttpStatusCode.Conflict, ErrorResponse("Email ou nome de utilizador já existente"))
            } else {
                call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Erro interno"))
            }
        }
    }
    configureUserJwt(jwtIssuer, jwtSecret)
    routing { userRoutes(userService, jwtIssuer, jwtSecret) }
}

@Serializable
data class ErrorResponse(val message: String)

private fun requiredEnv(name: String): String =
    System.getenv(name)?.takeIf(String::isNotBlank)
        ?: error("Environment variable $name is required.")
