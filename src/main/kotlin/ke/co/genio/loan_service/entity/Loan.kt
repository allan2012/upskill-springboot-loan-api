package ke.co.genio.loan_service.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "loans")
class Loan (
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?=null,

    val principalAmount: BigDecimal,
    val interestRate: BigDecimal,

    @Column(name = "term_months")
    val termInMonths: Int,
    val borrowerId: Long,

    val totalAmount: BigDecimal,

    var outstandingBalance: BigDecimal = BigDecimal.ZERO,

    @Enumerated(EnumType.STRING)
    var status: LoanStatus,

    @Version  // Instructs JPA to use this field for optimistic locking
    var version: Long = 0,

    var dueDate: LocalDate
)

enum class LoanStatus {
    PENDING,
    APPROVED,
    REJECTED,
    PAID
}