package ke.co.genio.loan_service.dto

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import ke.co.genio.loan_service.entity.RepaymentChannel
import java.math.BigDecimal

data class RepaymentRequest (
    @field:Positive
    val loanId: Long,

    @field:DecimalMin(value = "0.01", inclusive = true, message = "Repayment amount must be greater than zero.")
    @field:Digits(integer = 17, fraction = 2)
    val amount: BigDecimal,

    val channel: RepaymentChannel,

    @field:Size(max = 255)
    val transactionId: String? = null
)