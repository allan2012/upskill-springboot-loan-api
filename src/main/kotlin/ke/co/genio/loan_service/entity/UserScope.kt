package ke.co.genio.loan_service.entity

import jakarta.persistence.*
import java.io.Serializable

data class UserScopeId(
    val userId: Long = 0,
    val scope: String = ""
) : Serializable

@Entity
@Table(name = "user_scopes")
@IdClass(UserScopeId::class)
class UserScope(
    @Id val userId: Long,
    @Id val scope: String
)