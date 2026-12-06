package http

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.principal
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.application.install
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.serialization.Serializable
import service.UserService
import java.util.Date

@Serializable
data class UserCreateInputModel(
    val username: String,
    val nickname: String,
    val email: String,
    val password: String
)

@Serializable
data class UserLoginInputModel(val login: String, val password: String)

@Serializable
data class UserTokenOutputModel(val accessToken: String, val tokenType: String = "Bearer", val expiresIn: Long)

@Serializable
data class UserOutputModel(val id: Int, val username: String, val nickname: String, val email: String)

@Serializable
data class UserPublicOutputModel(val id: Int, val username: String)

/** Registers account routes. API keys are deliberately never accepted or stored by these endpoints. */
fun Route.userRoutes(userService: UserService, jwtIssuer: String, jwtSecret: String) {
    route("/api/users") {
        post {
            val input = call.receive<UserCreateInputModel>()
            val user = userService.register(input.username, input.nickname, input.email, input.password)
            call.response.header("Location", "/api/users/${user.id}")
            call.respond(HttpStatusCode.Created, user.toOutput())
        }

        post("/login") {
            val input = call.receive<UserLoginInputModel>()
            val user = userService.authenticate(input.login, input.password)
                ?: return@post call.respond(HttpStatusCode.Unauthorized)
            val expiresAt = System.currentTimeMillis() + TOKEN_TTL_MILLIS
            val token = JWT.create()
                .withIssuer(jwtIssuer)
                .withAudience(jwtIssuer)
                .withSubject(user.id.toString())
                .withExpiresAt(Date(expiresAt))
                .sign(Algorithm.HMAC256(jwtSecret))
            call.respond(
                UserTokenOutputModel(token, expiresIn = TOKEN_TTL_MILLIS / 1000)
            )
        }

        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest)
            val user = userService.getById(id)
                ?: return@get call.respond(HttpStatusCode.NotFound)
            call.respond(UserPublicOutputModel(user.id, user.username.username))
        }

        authenticate("auth-jwt") {
            get("/me") {
                val id = call.principal<JWTPrincipal>()?.payload?.subject?.toIntOrNull()
                    ?: return@get call.respond(HttpStatusCode.Unauthorized)
                val user = userService.getById(id)
                    ?: return@get call.respond(HttpStatusCode.NotFound)
                call.respond(user.toOutput())
            }
            post("/logout") {
                // JWT is stateless; the client discards it and it expires after one hour.
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}

fun io.ktor.server.application.Application.configureUserJwt(jwtIssuer: String, jwtSecret: String) {
    install(io.ktor.server.auth.Authentication) {
        jwt("auth-jwt") {
            verifier(
                JWT.require(Algorithm.HMAC256(jwtSecret))
                    .withIssuer(jwtIssuer)
                    .withAudience(jwtIssuer)
                    .build()
            )
            validate { credential ->
                if (credential.payload.subject?.toIntOrNull() != null) JWTPrincipal(credential.payload) else null
            }
        }
    }
}

private fun model.user.User.toOutput() =
    UserOutputModel(id, username.username, username.nickname, email.value)

const val TOKEN_TTL_MILLIS = 60 * 60 * 1000L
