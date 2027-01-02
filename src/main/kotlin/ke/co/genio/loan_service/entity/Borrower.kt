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


@Entity
@Table(name = "borrowers")
class Borrower (
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    var firstName: String,
    var lastName: String,
    var surname: String,
    var email: String,
    var phoneNumber: String,
    var address: String,
    var idNumber: String,
    var dateOfBirth: LocalDate,
    val createdAt: LocalDate = LocalDate.now(),
    var updatedAt: LocalDate = LocalDate.now(),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: BorrowerStatus = BorrowerStatus.ACTIVE
)

enum class BorrowerStatus {
    ACTIVE,
    INACTIVE,
    SUSPENDED
}