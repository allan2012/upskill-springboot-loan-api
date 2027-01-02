package ke.co.genio.loan_service.repository

import ke.co.genio.loan_service.entity.Repayment
import ke.co.genio.loan_service.entity.RepaymentChannel
import org.springframework.data.jpa.repository.JpaRepository

interface RepaymentRepository: JpaRepository<Repayment, Long> {

    fun findAllByBorrowerIdAndLoanId(borrowerId: Long, loanId: Long): List<Repayment>

    fun findByChannelAndTransactionId(channel: RepaymentChannel, transactionId: String): Repayment?
}