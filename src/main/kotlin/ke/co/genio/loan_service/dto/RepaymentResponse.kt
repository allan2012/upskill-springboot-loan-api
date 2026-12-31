package ke.co.genio.loan_service.dto

import java.math.BigDecimal

data class RepaymentResponse (
    val id: Long,
    val loanId: Long,
    val amount: BigDecimal,
    val repaymentDate: String,
    val borrowerId: Long
)