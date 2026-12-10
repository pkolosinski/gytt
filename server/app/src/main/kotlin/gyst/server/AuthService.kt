package gyst.server

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import gyst.contract.TokenResponse
import kotlinx.serialization.Serializable
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.time.Instant
import java.util.Base64

@Serializable
data class JwkKey(
    val kty: String,
    val alg: String,
    val use: String,
    val kid: String,
    val n: String,
    val e: String,
)

@Serializable
data class JwksResponse(
    val keys: List<JwkKey>,
)

class AuthService(
    private val keyId: String = "gyst-local-1",
    private val audience: String = "gyst-powersync",
    private val userId: String = "local-user",
) {
    private val publicKey: RSAPublicKey
    private val privateKey: RSAPrivateKey

    init {
        val generator = KeyPairGenerator.getInstance("RSA")
        generator.initialize(2048)
        val pair = generator.generateKeyPair()
        publicKey = pair.public as RSAPublicKey
        privateKey = pair.private as RSAPrivateKey
    }

    fun jwks(): JwksResponse = JwksResponse(
        keys =
        listOf(
            JwkKey(
                kty = "RSA",
                alg = "RS256",
                use = "sig",
                kid = keyId,
                n = base64UrlUnsigned(publicKey.modulus),
                e = base64UrlUnsigned(publicKey.publicExponent),
            ),
        ),
    )

    fun issueToken(): TokenResponse {
        val now = Instant.now()
        val token =
            JWT
                .create()
                .withKeyId(keyId)
                .withSubject(userId)
                .withAudience(audience)
                .withIssuedAt(now)
                .withExpiresAt(now.plusSeconds(3600))
                .sign(Algorithm.RSA256(publicKey, privateKey))
        return TokenResponse(token = token, userId = userId)
    }

    private fun base64UrlUnsigned(value: BigInteger): String {
        val bytes = value.toByteArray()
        val unsigned = if (bytes.size > 1 &&
            bytes[0] == 0.toByte()
        ) {
            bytes.copyOfRange(1, bytes.size)
        } else {
            bytes
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(unsigned)
    }
}
