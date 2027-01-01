package ke.co.genio.loan_service.repository

import ke.co.genio.loan_service.entity.User
import ke.co.genio.loan_service.entity.UserStatus
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<User, Long> {

    fun findByEmail(email: String): User?

    fun findByEmailAndStatus(email: String, status: UserStatus): User?

    fun findByIdAndStatus(id: Long, status: UserStatus): User?
}