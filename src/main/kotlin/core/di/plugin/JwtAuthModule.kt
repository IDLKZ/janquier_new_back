package kz.idl.core.di.plugin

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.application.Application
import io.ktor.server.auth.authentication
import io.ktor.server.auth.jwt.jwt
import kz.idl.core.config.JwtConfig
import kz.idl.core.failures.ApiUnauthorizedException
import kz.idl.core.secure.AppPrincipal

const val JWT_ACCESS_AUTH = "jwt-access"
const val JWT_REFRESH_AUTH = "jwt-refresh"

fun Application.configureJwtAuth(jwtConfig: JwtConfig) {
    authentication {
        jwt(JWT_ACCESS_AUTH) {
            realm = "janquier_clean_arch"
            verifier(
                JWT.require(Algorithm.HMAC256(jwtConfig.secret))
                    .withIssuer(jwtConfig.issuer)
                    .withAudience(jwtConfig.audience)
                    .build()
            )
            validate { credential ->
                val type = credential.payload.getClaim("type").asString()
                if (type != "ACCESS") return@validate null

                val userId = credential.payload.subject?.toLongOrNull()
                    ?: return@validate null
                val sessionId = credential.payload.getClaim("sid").asLong()
                    ?: return@validate null
                val role = credential.payload.getClaim("role").asString()
                val permissions = credential.payload
                    .getClaim("permissions")
                    .asList(String::class.java)
                    ?: emptyList()

                AppPrincipal(
                    userId = userId,
                    sessionId = sessionId,
                    role = role,
                    permissions = permissions,
                )
            }
            challenge { _, _ ->
                throw ApiUnauthorizedException()
            }
        }
        jwt(JWT_REFRESH_AUTH) {
            realm = "janquier_clean_arch"
            verifier(
                JWT.require(Algorithm.HMAC256(jwtConfig.secret))
                    .withIssuer(jwtConfig.issuer)
                    .withAudience(jwtConfig.audience)
                    .build()
            )
            validate { credential ->
                val type = credential.payload.getClaim("type").asString()
                if (type != "REFRESH") return@validate null

                val userId = credential.payload.subject?.toLongOrNull()
                    ?: return@validate null
                val sessionId = credential.payload.getClaim("sid").asLong()
                    ?: return@validate null

                AppPrincipal(
                    userId = userId,
                    sessionId = sessionId,
                    role = null,
                    permissions = emptyList(),
                )
            }
            challenge { _, _ ->
                throw ApiUnauthorizedException()
            }
        }
    }
}
