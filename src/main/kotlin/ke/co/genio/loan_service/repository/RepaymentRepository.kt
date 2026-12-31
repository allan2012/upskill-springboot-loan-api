package ke.co.genio.loan_service.repository

import ke.co.genio.loan_service.entity.Repayment
import org.springframework.data.jpa.repository.JpaRepository

interface RepaymentRepository: JpaRepository<Repayment, Long> {

    fun findAllByBorrowerIdAndLoanId(borrowerId: Int, loanId: Int): List<Repayment>
}