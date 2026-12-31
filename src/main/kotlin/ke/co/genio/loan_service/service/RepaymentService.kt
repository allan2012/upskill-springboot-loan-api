package ke.co.genio.loan_service.service

import jakarta.transaction.Transactional
import ke.co.genio.loan_service.dto.RepaymentRequest
import ke.co.genio.loan_service.dto.RepaymentResponse
import ke.co.genio.loan_service.entity.LoanStatus
import ke.co.genio.loan_service.entity.Repayment
import ke.co.genio.loan_service.repository.LoanRepository
import ke.co.genio.loan_service.repository.RepaymentRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDate

@Service
class RepaymentService(private val repaymentRepository: RepaymentRepository, private val loanRepository: LoanRepository) {

    fun getRepaymentsByBorrowerIdAndLoanId(borrowerId: Int, loanId: Int): List<Repayment> {
        return repaymentRepository.findAllByBorrowerIdAndLoanId(borrowerId as Long, loanId as Long)
    }

        @Transactional
    fun createRepayment(repayment: RepaymentRequest): RepaymentResponse {

        val loan = loanRepository.findById(repayment.loanId.toLong())

        if(loan.isEmpty) {
            throw IllegalArgumentException("Loan with ID ${repayment.loanId} does not exist.")
        }

        if(loan.get().status == LoanStatus.PAID) {
            throw IllegalArgumentException("Loan with ID ${repayment.loanId} has already been paid.")
        }

        val totalRepaymentAmount = getTotalRepaymentAmount(loan.get().borrowerId as Long, repayment.loanId as Long)

        if(totalRepaymentAmount.add(repayment.amount) > loan.get().totalAmount) {
            throw IllegalArgumentException("Repayment amount exceeds the total loan amount.")
        }

        var repayment = Repayment(
            loanId = repayment.loanId as Long,
            amount = repayment.amount as BigDecimal,
            channel = repayment.channel,
            transactionId = repayment.transactionId,
            borrowerId = loan.get().borrowerId as Long
        ).apply {
            if(totalRepaymentAmount.add(repayment.amount) == loan.get().totalAmount) {
                loan.get().status = LoanStatus.PAID
                loanRepository.save(loan.get())
            }
        }

        val savedRepayment = repaymentRepository.save(
            repayment
        )

        return RepaymentResponse(
            id = savedRepayment.id as Long,
            borrowerId = loan.get().borrowerId as Long,
            loanId = savedRepayment.loanId as Long,
            amount = savedRepayment.amount as BigDecimal,
            repaymentDate = LocalDate.now().toString()
        )
    }

    private fun getTotalRepaymentAmount(borrowerId: Long, loanId: Long): BigDecimal {
        val repayments = repaymentRepository.findAllByBorrowerIdAndLoanId(borrowerId as Long, loanId as Long)
        return repayments.fold(BigDecimal.ZERO) { acc, repayment -> acc + repayment.amount }
    }
}