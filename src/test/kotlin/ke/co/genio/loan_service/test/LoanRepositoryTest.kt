package ke.co.genio.loan_service.test

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import ke.co.genio.loan_service.TestcontainersConfiguration
import ke.co.genio.loan_service.entity.Loan
import ke.co.genio.loan_service.entity.LoanStatus
import ke.co.genio.loan_service.repository.LoanRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager

@DataJpaTest //loads only the JPA layer, which is faster than a full app start
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE) //stops Spring swapping in an in-memory database, so your real MySQL and Flyway migrations are used
@Import(TestcontainersConfiguration::class) //reuses the container setup the scaffold generated
class LoanRepositoryTest {

    @Autowired
    lateinit var loanRepository: LoanRepository

    @Autowired
    lateinit var entityManager: TestEntityManager


//    @Test
//    fun `test findByBorrowerId`() {
//        val loan = Loan(
//            principalAmount = 1250.toBigDecimal(),
//            interestRate = 5.toBigDecimal(),
//            termInMonths = 12,
//            borrowerId = 16765L,
//            status = LoanStatus.PENDING
//        )
//
//        val savedLoan = loanRepository.save(loan)
//        entityManager.flush()
//        entityManager.clear()
//
//        assertNotNull(savedLoan.id)
//
//        val borrowedLoan = loanRepository.findByBorrowerId(16765L);
//        assertEquals(1, borrowedLoan.size)
//        assertEquals(0, loan.principalAmount.compareTo(borrowedLoan[0].principalAmount))
//    }
}