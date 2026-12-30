package ke.co.genio.loan_service.service

import com.nimbusds.jose.JOSEObjectType
import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.MACSigner
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import java.time.Instant
import java.util.Base64
import java.util.Date

class AuthService {

    private val expiresInSeconds: Long = 3600

    fun generateToken(username: String, scopes: String): String {
        val secret = System.getenv("JWT_SECRET") ?: error("JWT_SECRET is missing")
        val secretBytes = Base64.getDecoder().decode(secret)
        val signer = MACSigner(secretBytes)
        val now = Instant.now()
        val claims = JWTClaimsSet.Builder()
            .subject(username)
            .claim("scope", scopes)
            .issueTime(Date.from(now))
            .expirationTime(Date.from(now.plusSeconds(expiresInSeconds)))
            .build()

        val header = JWSHeader.Builder(JWSAlgorithm.HS256)
            .type(JOSEObjectType.JWT)
            .build()

        val jwt = SignedJWT(header, claims)

        jwt.sign(signer)

        return jwt.serialize()
    }

    fun authenticateUser(username: String, password: String): Boolean {
        val validUsername = System.getenv("AUTH_USERNAME") ?: error("AUTH_USERNAME is missing")
        val validPassword = System.getenv("AUTH_PASSWORD") ?: error("AUTH_PASSWORD is missing")

        return username == validUsername && password == validPassword
    }

    fun generateTokenForUser(username: String): String {
        val scopes = System.getenv("AUTH_SCOPES") ?: error("AUTH_SCOPES is missing")
        return generateToken(username, scopes)
    }

    fun deleteToken(token: String) {

    }

    fun revokeToken(token: String) {
        deleteToken(token)
    }
}