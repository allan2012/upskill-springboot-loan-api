package ke.co.genio.loan_service.entity

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "users")
class User (
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    val email: String,
    val passwordHash: String,

    @Enumerated(EnumType.STRING)
    val status: UserStatus
)

enum class UserStatus {
    PENDING,
    ACTIVE,
    SUSPENDED,
    DELETED
}