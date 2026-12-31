package ke.co.genio.loan_service.service

import jakarta.transaction.Transactional
import ke.co.genio.loan_service.dto.RepaymentRequest
import ke.co.genio.loan_service.dto.RepaymentResponse
import ke.co.genio.loan_service.entity.LoanStatus
import ke.co.genio.loan_service.entity.Repayment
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

        val loan = loanRepository.findByIdOrNull(repayment.loanId) ?:
            throw IllegalArgumentException("Loan with ID ${repayment.loanId} does not exist.")

        if(loan.status != LoanStatus.APPROVED) {
            throw IllegalArgumentException("Loan with ID ${repayment.loanId} is in Invalid state.")
        }

        if(loan.outstandingBalance.minus(repayment.amount) < BigDecimal.ZERO) {
            throw IllegalArgumentException("Repayment amount exceeds the total loan amount.")
        }

        var repayment = Repayment(
            loanId = repayment.loanId,
            amount = repayment.amount,
            channel = repayment.channel,
            transactionId = repayment.transactionId,
            borrowerId = loan.borrowerId
        ).apply {
            if(loan.outstandingBalance.add(repayment.amount).compareTo(loan.totalAmount) == 0) {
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
}