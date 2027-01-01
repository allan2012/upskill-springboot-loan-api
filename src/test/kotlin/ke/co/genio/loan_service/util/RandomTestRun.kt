package ke.co.genio.loan_service.util

import ke.co.genio.loan_service.entity.User
import ke.co.genio.loan_service.entity.UserScope
import ke.co.genio.loan_service.entity.UserStatus
import ke.co.genio.loan_service.repository.UserScopeRepository
import ke.co.genio.loan_service.service.UserService
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.crypto.factory.PasswordEncoderFactories

@SpringBootTest
class RandomTestRun {

    @Autowired
    lateinit var userService: UserService

    @Autowired
    lateinit var userScopeRepository: UserScopeRepository

    @Test
    fun createUser() {
        val encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder()

        val user = User(
            email = "allan@test.com",
            passwordHash = requireNotNull(encoder.encode("password123")),
            status = UserStatus.ACTIVE
        )

        val savedUser = userService.createUser(user)
        println("User created with ID: ${savedUser.id}")
    }

    @Test
    fun addScopesToUser() {
        val userId = 1L // Replace with the actual user ID you want to add scopes to

        val scopes = listOf(
            "loans:read",
            "loans:write",
            "users:read",
            "users:write",
            "repayments:write",
            "repayments:read",
            "borrowers:write",
            "borrowers:read"
        )

        scopes.forEach { scope ->
            val userScope = UserScope(userId = userId, scope = scope)
            // Save the userScope using your repository or service
            userScopeRepository.save(userScope)
            println("Added scope: $scope to user ID: $userId")
        }
    }
}