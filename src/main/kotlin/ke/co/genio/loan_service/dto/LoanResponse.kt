package ke.co.genio.loan_service.dto

import java.math.BigDecimal

data class LoanResponse (
    val id: Long,
    val principalAmount: BigDecimal,
    val interestRate: BigDecimal,
    val termInMonths: Int,
    val borrowerId: Long,
    val status: String
)