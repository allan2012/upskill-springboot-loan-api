package ke.co.genio.loan_service.dto

import java.math.BigDecimal
import java.time.LocalDate

data class LoanResponse (
    val id: Long,
    val principalAmount: BigDecimal,
    val interestRate: BigDecimal,
    val termInMonths: Int,
    val borrowerId: Long,
    val status: String,
    val totalAmount: BigDecimal,
    val outstandingBalance: BigDecimal,
    val dueDate: LocalDate
)