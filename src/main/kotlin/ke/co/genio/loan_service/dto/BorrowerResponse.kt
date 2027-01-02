package ke.co.genio.loan_service.dto

import ke.co.genio.loan_service.entity.BorrowerStatus
import java.io.Serializable
import java.time.LocalDate
import java.util.*

/**
 * DTO for {@link ke.co.genio.loan_service.entity.Borrower}
 */
data class BorrowerResponse(
    val id: Long? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val surname: String? = null,
    val email: String? = null,
    val phoneNumber: String? = null,
    val address: String? = null,
    val idNumber: String? = null,
    val dateOfBirth: LocalDate? = null,
    val createdAt: LocalDate = LocalDate.now(),
    val updatedAt: LocalDate = LocalDate.now(),
    val status: BorrowerStatus = BorrowerStatus.ACTIVE
) : Serializable