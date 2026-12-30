package ke.co.genio.loan_service.util


import com.nimbusds.jose.JOSEObjectType
import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.MACSigner
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import java.time.Instant
import java.util.Base64
import java.util.Date

fun generateToken(username: String, scopes: String, expiresInSeconds: Long = 3600): String {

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

fun main() {

    val readToken = generateToken(
        username = "john",
        scopes = "loans:read"
    )

    val approvalToken = generateToken(
        username = "allan",
        scopes = "loans:read loans:approve"
    )

    println("READ TOKEN")
    println(readToken)

    println()

    println("APPROVAL TOKEN")
    println(approvalToken)
}