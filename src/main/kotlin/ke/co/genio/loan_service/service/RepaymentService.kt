package ke.co.genio.loan_service.service

import jakarta.transaction.Transactional
import ke.co.genio.loan_service.dto.RepaymentRequest
import ke.co.genio.loan_service.dto.RepaymentResponse
import ke.co.genio.loan_service.entity.Loan
import ke.co.genio.loan_service.entity.LoanStatus
import ke.co.genio.loan_service.entity.Repayment
import ke.co.genio.loan_service.exception.DuplicateTransactionException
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
    fun createRepayment(request: RepaymentRequest): RepaymentResponse {

        val loan = loanRepository.findByIdOrNull(request.loanId) ?: throw LoanNotFoundException(request.loanId)

        validateRepayment(loan, request)

        val repayment = Repayment(
            loanId = request.loanId,
            amount = request.amount,
            channel = request.channel,
            transactionId = request.transactionId,
            borrowerId = loan.borrowerId
        ).apply {
            if(loan.outstandingBalance.minus(request.amount).compareTo(BigDecimal.ZERO) == 0) {
                loan.status = LoanStatus.PAID
            }
            loan.outstandingBalance = loan.outstandingBalance.minus(request.amount)
            loanRepository.save(loan)
        }

        val savedRepayment = repaymentRepository.save(
            repayment
        )

        return RepaymentResponse(
            id = requireNotNull(savedRepayment.id),
            borrowerId = loan.borrowerId,
            loanId = savedRepayment.loanId,
            amount = savedRepayment.amount,
            repaymentDate = LocalDate.now().toString()
        )
    }

    private fun validateRepayment(loan: Loan, request: RepaymentRequest) {

        request.transactionId?.let { transactionId ->
            val existingRepayment = repaymentRepository.findByChannelAndTransactionId(request.channel, transactionId)

            if(existingRepayment != null) {
                throw DuplicateTransactionException(transactionId, request.channel.name)
            }
        }

        if(loan.status != LoanStatus.APPROVED) {
            throw InvalidLoanStateException(request.loanId, loan.status.name, "REPAYMENT")
        }

        if(loan.outstandingBalance.minus(request.amount) < BigDecimal.ZERO) {
            throw RepaymentExceedsOutstandingBalanceException(request.amount, loan.outstandingBalance)
        }
    }
}