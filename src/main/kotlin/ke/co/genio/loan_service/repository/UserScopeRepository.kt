package ke.co.genio.loan_service.repository

import ke.co.genio.loan_service.entity.UserScope
import ke.co.genio.loan_service.entity.UserScopeId
import org.springframework.data.jpa.repository.JpaRepository

interface UserScopeRepository : JpaRepository<UserScope, UserScopeId> {

    fun findAllByUserId(userId: Long): List<UserScope>

    fun findAllByScope(scope: String): List<UserScope>

    fun existsByUserIdAndScope(userId: Long, scope: String): Boolean

    fun deleteAllByUserId(userId: Long): Long
}