package ke.co.genio.loan_service.controller

import ke.co.genio.loan_service.dto.LoginRequest
import ke.co.genio.loan_service.dto.LoginResponse
import ke.co.genio.loan_service.service.AuthService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("v1/auth")
class AuthController(private val authService: AuthService) {

    @PostMapping("/login")
    fun loginUser(@RequestBody credentials: LoginRequest): LoginResponse? {
        return authService.loginUser(credentials.email, credentials.password)
    }

    @PostMapping("/refresh-token")
    fun refreshToken(@RequestBody refreshToken: String): LoginResponse? {
        return authService.refreshToken(refreshToken)
    }
}