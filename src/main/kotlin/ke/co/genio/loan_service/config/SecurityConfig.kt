package ke.co.genio.loan_service.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.web.SecurityFilterChain
import java.util.Base64
import javax.crypto.spec.SecretKeySpec

@Configuration
class SecurityConfig {

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {

        http
            .csrf { it.disable() }

            .sessionManagement {
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }

            .authorizeHttpRequests { auth ->

                // Public endpoints
                auth.requestMatchers(
                    "/actuator/health",
                    "/error"
                ).permitAll()

                // Approve and reject loans
                auth.requestMatchers(HttpMethod.POST,
                    "/v1/loans/*/approve",
                    "/v1/loans/*/reject"
                ).hasAuthority("SCOPE_loans:approve")

                // Read loans
                auth.requestMatchers(HttpMethod.GET, "/v1/loans/**").hasAuthority("SCOPE_loans:read")

                //auth.requestMatchers(HttpMethod.GET, "/v1/loans/borrower/**").hasAuthority("SCOPE_loans:read")

                // Create loans
                auth.requestMatchers(
                    HttpMethod.POST,
                    "/v1/loans"
                ).hasAuthority("SCOPE_loans:write")

                // Deny all other loan operations
                auth.requestMatchers("/v1/loans/**").denyAll()

                // Require authentication for remaining endpoints
                auth.anyRequest().authenticated()
            }

            .oauth2ResourceServer { oauth2 ->
                oauth2.jwt { }
            }

        return http.build()
    }

    @Bean
    fun jwtDecoder(@Value("\${jwt.secret}") secret: String): JwtDecoder {
        val secretBytes  = Base64.getDecoder().decode(secret)

        require(secretBytes.size == 32) {
            "secret must be 32 bytes"
        }

        val secretKey = SecretKeySpec(secretBytes, "HmacSHA256")

        return NimbusJwtDecoder
            .withSecretKey(secretKey)
            .macAlgorithm(MacAlgorithm.HS256)
            .build()
    }
}