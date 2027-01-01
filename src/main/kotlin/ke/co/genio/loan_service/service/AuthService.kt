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
import org.springframework.security.crypto.factory.PasswordEncoderFactories
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.Base64
import java.util.Date

@Service
class AuthService(private val userService: UserService, private val userScopeRepository: UserScopeRepository) {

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

    private fun verifyCredentials(email: String, password: String): User? {
        val user = userService.getActiveUserByEmail(email)
            ?: throw InvalidCredentialsException()

        if (encoder.matches(password, user.passwordHash)) {
            return user
        }

        return null
    }

    fun refreshToken(refreshToken: String): LoginResponse? {
        // Verify the refresh token and extract the user ID
        val userId = try {
            val jwt = SignedJWT.parse(refreshToken)
            val claims = jwt.jwtClaimsSet
            val tokenType = claims.getStringClaim("token_type")
            if (tokenType != "refresh") {
                throw InvalidCredentialsException()
            }
            claims.subject.toLong()
        } catch (e: Exception) {
            throw InvalidCredentialsException()
        }

        val user = userService.getActiveUserByEmail(userId.toString()) ?: throw InvalidCredentialsException()

        val accessToken = generateTokenForUser(user)
        val newRefreshToken = generateRefreshTokenForUser(user)

        return LoginResponse(
            accessToken = accessToken,
            refreshToken = newRefreshToken,
            expiresIn = expiresInSeconds
        )
    }

    fun loginUser(email: String, password: String): LoginResponse? {
        return verifyCredentials(email, password)?.let {
            val accessToken = generateTokenForUser(it)
            val refreshToken = generateRefreshTokenForUser(it)
            LoginResponse(
                accessToken = accessToken,
                refreshToken = refreshToken,
                expiresIn = expiresInSeconds
            )
        }
    }
}