package ke.co.genio.loan_service.repository

import ke.co.genio.loan_service.entity.Loan
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

interface LoanRepository : JpaRepository<Loan, Long> {
    fun findByBorrowerId(borrowerId: Long): List<Loan>

    fun findByBorrowerId(borrowerId: Long, pageable: Pageable): Page<Loan>
}