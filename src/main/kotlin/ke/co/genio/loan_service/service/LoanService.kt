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

@Service
class LoanService(
    private val loanRepository: LoanRepository,
    private val borrowerService: BorrowerService,
    private val notificationService: NotificationService) {

    @Transactional
    fun createLoan(request: CreateLoanRequest): LoanResponse {

        if(!borrowerService.checkBorrowerExists(request.borrowerId)) {
            throw InvalidLoanStateException(request.borrowerId, "Borrower does not exist", LoanStatus.PENDING.name)
        }

        if (checkUnclosedLoans(request.borrowerId)) {
            throw InvalidLoanStateException(request.borrowerId, "There are unclosed loans", LoanStatus.PENDING.name)
        }
        val savedLoan = loanRepository.save(request.toEntity().apply {
            this.outstandingBalance = this.totalAmount
        })
        return savedLoan.toResponse()
    }

    private fun checkUnclosedLoans(borrowerId: Long): Boolean {
        val loans = loanRepository.findByBorrowerId(borrowerId)
        return loans.any { it.status == LoanStatus.PENDING || it.status == LoanStatus.APPROVED }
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
            throw InvalidLoanStateException(id, loan.status.name, LoanStatus.APPROVED.name)
        }
        loan.status = LoanStatus.APPROVED
        val updatedLoan = loanRepository.save(loan)

        notificationService.sendLoanApprovedEmail(
            to = borrowerService.getBorrowerEntityById(loan.borrowerId).email,
            subject = "Loan Approved",
            body = "Your loan with ID ${loan.id} has been approved."
        )

        return updatedLoan.toResponse()
    }

    @Transactional
    fun rejectLoan(id: Long): LoanResponse {
        val loan = loanRepository.findById(id).orElseThrow { LoanNotFoundException(id) }
        if (loan.status != LoanStatus.PENDING) {
            throw InvalidLoanStateException(id, loan.status.name, LoanStatus.REJECTED.name)
        }
        loan.status = LoanStatus.REJECTED
        val updatedLoan = loanRepository.save(loan)
        return updatedLoan.toResponse()
    }

    @Transactional(readOnly = true)
    fun listLoansByBorrower(borrowerId: Long, pageable: Pageable): Page<LoanResponse> {
        val loans = loanRepository.findByBorrowerId(borrowerId, pageable)
        return loans.map { it.toResponse() }
    }

}