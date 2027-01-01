package ke.co.genio.loan_service.service

import ke.co.genio.loan_service.entity.User
import ke.co.genio.loan_service.entity.UserStatus
import ke.co.genio.loan_service.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class UserService (private val userRepository: UserRepository) {


    fun createUser(user: User): User {
        return userRepository.save(user)
    }

    fun getActiveUserByEmail(email: String): User? {
        return userRepository.findByEmailAndStatus(email, UserStatus.ACTIVE)
    }

    fun getActiveUserById(id: Long): User? {
        return userRepository.findByIdAndStatus(id, UserStatus.ACTIVE)
    }

}