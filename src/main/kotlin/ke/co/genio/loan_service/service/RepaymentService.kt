package ke.co.genio.loan_service.service

import ke.co.genio.loan_service.dto.RepaymentResponse
import ke.co.genio.loan_service.entity.LoanStatus
import ke.co.genio.loan_service.entity.Repayment
import ke.co.genio.loan_service.repository.LoanRepository
import ke.co.genio.loan_service.repository.RepaymentRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class RepaymentService(private val repaymentRepository: RepaymentRepository, private val loanRepository: LoanRepository) {

    fun getRepaymentsByBorrowerIdAndLoanId(borrowerId: Int, loanId: Int): List<Repayment> {
        return repaymentRepository.findAllByBorrowerIdAndLoanId(borrowerId, loanId)
    }

    fun createRepayment(repayment: Repayment): RepaymentResponse {

        val loan = loanRepository.findById(repayment.loanId.toLong())

        if(loan.isEmpty) {
            throw IllegalArgumentException("Loan with ID ${repayment.loanId} does not exist.")
        }

        if(loan.get().status == LoanStatus.PAID) {
            throw IllegalArgumentException("Loan with ID ${repayment.loanId} has already been paid.")
        }

        val totalRepaymentAmount = getTotalRepaymentAmount(repayment.borrowerId, repayment.loanId)

        if(totalRepaymentAmount.add(repayment.amount) > loan.get().totalAmount) {
            throw IllegalArgumentException("Repayment amount exceeds the total loan amount.")
        }

        val savedRepayment = repaymentRepository.save(repayment)

        return RepaymentResponse(
            id = savedRepayment.id as Long,
            borrowerId = savedRepayment.borrowerId,
            loanId = savedRepayment.loanId,
            amount = savedRepayment.amount as BigDecimal,
            repaymentDate = savedRepayment.createdAt.toString()
        )
    }

    private fun getTotalRepaymentAmount(borrowerId: Int, loanId: Int): BigDecimal {
        val repayments = repaymentRepository.findAllByBorrowerIdAndLoanId(borrowerId, loanId)
        return repayments.fold(BigDecimal.ZERO) { acc, repayment -> acc + repayment.amount }
    }
}