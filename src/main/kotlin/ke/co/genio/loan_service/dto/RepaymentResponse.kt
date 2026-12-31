package ke.co.genio.loan_service.dto

import java.math.BigDecimal

data class RepaymentResponse (
    val id: Long,
    val borrowerId: Int,
    val loanId: Int,
    val amount: BigDecimal,
    val repaymentDate: String
)