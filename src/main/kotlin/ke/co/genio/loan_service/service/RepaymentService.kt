package ke.co.genio.loan_service.service

import jakarta.transaction.Transactional
import ke.co.genio.loan_service.dto.RepaymentRequest
import ke.co.genio.loan_service.dto.RepaymentResponse
import ke.co.genio.loan_service.entity.Loan
import ke.co.genio.loan_service.entity.LoanStatus
import ke.co.genio.loan_service.entity.Repayment
import ke.co.genio.loan_service.exception.InvalidLoanStateException
import ke.co.genio.loan_service.exception.LoanNotFoundException
import ke.co.genio.loan_service.exception.RepaymentExceedsOutstandingBalanceException
import ke.co.genio.loan_service.repository.LoanRepository
import ke.co.genio.loan_service.repository.RepaymentRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDate

@Service
class RepaymentService(private val repaymentRepository: RepaymentRepository, private val loanRepository: LoanRepository) {

    @Transactional
    fun createRepayment(repayment: RepaymentRequest): RepaymentResponse {

        val loan = loanRepository.findByIdOrNull(repayment.loanId) ?: throw LoanNotFoundException(repayment.loanId)

        validateRepayment(loan, repayment);

        var repayment = Repayment(
            loanId = repayment.loanId,
            amount = repayment.amount,
            channel = repayment.channel,
            transactionId = repayment.transactionId,
            borrowerId = loan.borrowerId
        ).apply {
            if(loan.outstandingBalance.minus(repayment.amount).compareTo(loan.totalAmount) == 0) { //@@todo check this logic
                loan.status = LoanStatus.PAID
            }
            loan.outstandingBalance = loan.outstandingBalance.minus(repayment.amount)
            loanRepository.save(loan)
        }

        val savedRepayment = repaymentRepository.save(
            repayment
        )

        return RepaymentResponse(
            id = savedRepayment.id as Long,
            borrowerId = loan.borrowerId,
            loanId = savedRepayment.loanId,
            amount = savedRepayment.amount,
            repaymentDate = LocalDate.now().toString()
        )
    }

    private fun validateRepayment(loan: Loan, repayment: RepaymentRequest) {
        if(loan.status != LoanStatus.APPROVED) {
            throw InvalidLoanStateException(repayment.loanId, loan.status.name, "REPAYMENT")
        }

        if(loan.outstandingBalance.minus(repayment.amount) < BigDecimal.ZERO) {
            throw RepaymentExceedsOutstandingBalanceException(repayment.amount, loan.outstandingBalance)
        }
    }
}