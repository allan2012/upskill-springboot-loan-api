package ke.co.genio.loan_service.service

import com.nimbusds.jose.JOSEObjectType
import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.MACSigner
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import ke.co.genio.loan_service.dto.LoginResponse
import ke.co.genio.loan_service.entity.User
import ke.co.genio.loan_service.exception.InvalidCredentialsException
import ke.co.genio.loan_service.repository.UserScopeRepository
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.security.crypto.factory.PasswordEncoderFactories
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.Base64
import java.util.Date

@Service
class AuthService(
    private val userService: UserService,
    private val userScopeRepository: UserScopeRepository,
    private val refreshJwtDecoder: JwtDecoder
) {

    private val expiresInSeconds: Long = 3600

    private val encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder()

    private fun generateToken(userId: Long, secret: String, tokenType: String, scopes: String? = null): String {
        val secretBytes = Base64.getDecoder().decode(secret)
        val signer = MACSigner(secretBytes)
        val now = Instant.now()

        val claims = JWTClaimsSet.Builder()
            .subject(userId.toString())
            .claim("token_type", tokenType)
            .issueTime(Date.from(now))
            .expirationTime(Date.from(now.plusSeconds(expiresInSeconds)))

        if(scopes != null) {
            claims.claim("scope", scopes)
        }

        val header = JWSHeader.Builder(JWSAlgorithm.HS256)
            .type(JOSEObjectType.JWT)
            .build()

        val jwt = SignedJWT(header, claims.build())

        jwt.sign(signer)

        return jwt.serialize()
    }

    private fun generateTokenForUser(user: User): String {

        val scopesString = userScopeRepository
            .findAllByUserId(requireNotNull(user.id))
            .joinToString(" ") { it.scope }

        return generateToken(
            user.id!!,
            System.getenv("JWT_SECRET") ?: error("JWT_SECRET is missing"),
            "access",
            scopesString
        )
    }

    private fun generateRefreshTokenForUser(user: User): String {
        return generateToken(
            user.id!!,
            System.getenv("JWT_REFRESH_SECRET") ?: error("JWT_REFRESH_SECRET is missing"),
            "refresh"
        )
    }

    private fun verifyCredentials(email: String, password: String): User {
        val user = userService.getActiveUserByEmail(email)
            ?: throw InvalidCredentialsException()

        if (!encoder.matches(password, user.passwordHash)) {
            throw InvalidCredentialsException()
        }

        return user
    }

    @Qualifier("refreshJwtDecoder")
    fun refreshToken(refreshToken: String): LoginResponse? {

        val jwt = try {
            refreshJwtDecoder.decode(refreshToken)
        } catch (e: Exception) {
            throw InvalidCredentialsException()
        }

        val userId = jwt.subject?.toLongOrNull() ?: throw InvalidCredentialsException()

        val user = userService.getActiveUserById(userId) ?: throw InvalidCredentialsException()

        val accessToken = generateTokenForUser(user)
        val newRefreshToken = generateRefreshTokenForUser(user)

        return LoginResponse(
            accessToken = accessToken,
            refreshToken = newRefreshToken,
            expiresIn = expiresInSeconds
        )
    }

    fun loginUser(email: String, password: String): LoginResponse? {
        val user = verifyCredentials(email, password)
        val accessToken = generateTokenForUser(user)
        val refreshToken = generateRefreshTokenForUser(user)
        return LoginResponse(
            accessToken = accessToken,
            refreshToken = refreshToken,
                expiresIn = expiresInSeconds
            )
        }
}