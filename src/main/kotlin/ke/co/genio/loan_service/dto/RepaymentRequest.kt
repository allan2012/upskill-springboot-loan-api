package ke.co.genio.loan_service.dto

import ke.co.genio.loan_service.entity.RepaymentChannel
import java.math.BigDecimal

data class RepaymentRequest (
    val loanId: Long,
    val amount: BigDecimal,
    val channel: RepaymentChannel,
    val transactionId: String? = null
)