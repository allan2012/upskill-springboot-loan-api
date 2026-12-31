package ke.co.genio.loan_service.service

import ke.co.genio.loan_service.dto.CreateLoanRequest
import ke.co.genio.loan_service.dto.LoanResponse
import ke.co.genio.loan_service.entity.LoanStatus
import ke.co.genio.loan_service.exception.InvalidLoanStateException
import ke.co.genio.loan_service.exception.LoanNotFoundException
import ke.co.genio.loan_service.mapper.toEntity
import ke.co.genio.loan_service.mapper.toResponse
import ke.co.genio.loan_service.repository.LoanRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

@Service
class LoanService(private val loanRepository: LoanRepository) {

    @Transactional
    fun createLoan(request: CreateLoanRequest): LoanResponse {
        if (checkUnclosedLoans(request.borrowerId)) {
            //@TODO: Add a custom exception for unclosed loans
            throw InvalidLoanStateException(request.borrowerId, "There are unclosed loans", LoanStatus.PENDING.name)
        }
        val savedLoan = loanRepository.save(request.toEntity())
        savedLoan.dueDate = computeDueDate(savedLoan.termInMonths)
        return savedLoan.toResponse()
    }

    private fun checkUnclosedLoans(borrowerId: Long): Boolean {
        val loans = loanRepository.findByBorrowerId(borrowerId)
        return loans.any { it.status == LoanStatus.PENDING || it.status == LoanStatus.APPROVED }
    }

    private fun computeTotalAmount(principalAmount: BigDecimal, interestRate: BigDecimal, termInMonths: Int): BigDecimal {
        val totalInterestAmount = interestRate.multiply(principalAmount)
        val totalAmount = principalAmount.add(totalInterestAmount)
        return totalAmount
    }

    private fun computeDueDate(termInMonths: Int): LocalDate {
        val currentDate = java.time.LocalDate.now()
        val dueDate = currentDate.plusMonths(termInMonths.toLong())
        return dueDate
    }

    @Transactional(readOnly = true)
    fun getLoan(id: Long): LoanResponse {
        val loan = loanRepository.findById(id).orElseThrow { LoanNotFoundException(id) }
        return loan.toResponse()
    }

    @Transactional
    fun approveLoan(id: Long): LoanResponse {
        val loan = loanRepository.findById(id).orElseThrow { LoanNotFoundException(id) }
        if (loan.status != LoanStatus.PENDING) {
            throw InvalidLoanStateException(loan.id as Long, loan.status.name, LoanStatus.APPROVED.name)
        }
        loan.status = LoanStatus.APPROVED
        val updatedLoan = loanRepository.save(loan)
        return updatedLoan.toResponse()
    }

    @Transactional
    fun rejectLoan(id: Long): LoanResponse {
        val loan = loanRepository.findById(id).orElseThrow { LoanNotFoundException(id) }
        if (loan.status != LoanStatus.PENDING) {
            throw InvalidLoanStateException(loan.id as Long, loan.status.name, LoanStatus.REJECTED.name)
        }
        loan.status = LoanStatus.REJECTED
        val updatedLoan = loanRepository.save(loan)
        return updatedLoan.toResponse()
    }

    fun listLoansByBorrower(borrowerId: Long, pageable: Pageable): Page<LoanResponse> {
        val loans = loanRepository.findByBorrowerId(borrowerId, pageable)
        return loans.map { it.toResponse() }
    }

}