package ke.co.genio.loan_service.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "repayments")
class Repayment(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    val borrowerId: Long,

    val loanId: Long,

    @Column(nullable = false, precision = 19, scale = 2)
    val amount: BigDecimal,

    @Enumerated(EnumType.STRING)
    val channel: RepaymentChannel,

    @Column(length = 255)
    val transactionId: String? = null,

    @Column(insertable = false, updatable = false)
    val createdAt: Instant? = null,

    @Column(insertable = false, updatable = false)
    val updatedAt: Instant? = null
)

enum class RepaymentChannel {
    CASH,
    BANK,
    `M-PESA`
}