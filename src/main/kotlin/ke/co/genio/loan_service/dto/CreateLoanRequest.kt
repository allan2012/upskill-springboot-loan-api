package ke.co.genio.loan_service.dto

import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Positive
import java.math.BigDecimal

data class CreateLoanRequest (
    @field:DecimalMin("10.00", message = "Principal amount must be at least 10.00")
    val principalAmount: BigDecimal,

    @field:DecimalMin("0.00", message = "Interest rate must be at least 0.00")
    @field:DecimalMax("100.00", message = "Interest rate must be at most 100.00")
    val interestRate: BigDecimal,

    @field:Min(1, message = "Term in months must be at least 1")
    @field:Max(120, message = "Term in months must be at most 120")
    val termInMonths: Int,

    @field:Positive
    val borrowerId: Long
)