package ke.co.genio.loan_service.repository

import ke.co.genio.loan_service.entity.Borrower
import org.springframework.data.jpa.repository.JpaRepository

interface BorrowerRepository : JpaRepository<Borrower, Long> {
}