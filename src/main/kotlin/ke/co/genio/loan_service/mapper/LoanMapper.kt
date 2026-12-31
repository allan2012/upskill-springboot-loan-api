package ke.co.genio.loan_service.mapper

import ke.co.genio.loan_service.dto.CreateLoanRequest
import ke.co.genio.loan_service.dto.LoanResponse
import ke.co.genio.loan_service.entity.Loan
import ke.co.genio.loan_service.entity.LoanStatus

/*
This is called an Extension Function in Kotlin.
It allows you to add functionality to an existing class without modifying its original definition.
 */
fun CreateLoanRequest.toEntity(): Loan {
    return Loan(
        principalAmount = principalAmount,
        interestRate = interestRate,
        termInMonths = termInMonths,
        borrowerId = borrowerId,
        status = LoanStatus.PENDING,
        totalAmount = principalAmount.add(interestRate.multiply(principalAmount)),
        dueDate = java.time.LocalDate.now().plusMonths(termInMonths.toLong())
    )
}

fun Loan.toResponse(): LoanResponse {
    return LoanResponse(
        id = requireNotNull(id),
        principalAmount = principalAmount,
        interestRate = interestRate,
        termInMonths = termInMonths,
        borrowerId = borrowerId,
        status = status.name,
        totalAmount = totalAmount,
        outstandingBalance = outstandingBalance,
        dueDate = dueDate
    )
}