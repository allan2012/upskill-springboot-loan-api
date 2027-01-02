package ke.co.genio.loan_service.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDate
import java.util.Date
import kotlin.experimental.ExperimentalNativeApi


@Entity
@Table(name = "borrowers")
class Borrower (
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val firstName: String,
    val lastName: String,
    val surname: String,
    val email: String,
    val phoneNumber: String,
    val address: String,
    val idNumber: String,
    val dateOfBirth: LocalDate,
    val createdAt: LocalDate = LocalDate.now(),
    val updatedAt: LocalDate = LocalDate.now(),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: BorrowerStatus = BorrowerStatus.ACTIVE
)

enum class BorrowerStatus {
    ACTIVE,
    INACTIVE,
    SUSPENDED
}