package ke.co.genio.loan_service.service

import jakarta.persistence.EntityManager
import jakarta.persistence.OptimisticLockException
import ke.co.genio.loan_service.TestcontainersConfiguration
import ke.co.genio.loan_service.dto.RepaymentRequest
import ke.co.genio.loan_service.entity.Loan
import ke.co.genio.loan_service.entity.LoanStatus
import ke.co.genio.loan_service.entity.RepaymentChannel
import ke.co.genio.loan_service.repository.LoanRepository
import ke.co.genio.loan_service.repository.RepaymentRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito.doAnswer
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.context.annotation.Import
import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.util.Optional
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration::class, RepaymentService::class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class RepaymentConcurrencyTest {

    @MockitoSpyBean
    lateinit var loanRepository: LoanRepository

    @Autowired
    lateinit var repaymentRepository: RepaymentRepository

    @Autowired
    lateinit var repaymentService: RepaymentService

    @Autowired
    lateinit var entityManager: EntityManager

    @Test
    fun `only one concurrent repayment succeeds when their total exceeds the balance`() {
        val borrowerId = 12345L
        val loan = loanRepository.save(
            Loan(
                principalAmount = BigDecimal("1000.00"),
                interestRate = BigDecimal.ZERO,
                termInMonths = 12,
                borrowerId = borrowerId,
                totalAmount = BigDecimal("1000.00"),
                outstandingBalance = BigDecimal("1000.00"),
                status = LoanStatus.APPROVED,
                dueDate = LocalDate.now().plusMonths(12)
            )
        )
        val loanId = requireNotNull(loan.id)
        val bothLoansRead = CyclicBarrier(2)
        val executor = Executors.newFixedThreadPool(2) { task ->
            Thread(task, "repayment-concurrency-worker")
        }

        // Spring Data's repository proxy has no concrete findById method for the spy to call.
        doAnswer {
            val result = Optional.ofNullable(entityManager.find(Loan::class.java, loanId))
            if (Thread.currentThread().name == "repayment-concurrency-worker") {
                bothLoansRead.await(10, TimeUnit.SECONDS)
            }
            result
        }.`when`(loanRepository).findById(loanId)

        try {
            val results = (1..2).map { number ->
                executor.submit<Result<*>> {
                    runCatching {
                        repaymentService.createRepayment(
                            RepaymentRequest(
                                loanId = loanId,
                                amount = BigDecimal("700.00"),
                                channel = RepaymentChannel.BANK,
                                transactionId = "concurrency-$loanId-$number"
                            )
                        )
                    }
                }
            }.map { it.get(30, TimeUnit.SECONDS) }

            assertEquals(1, results.count { it.isSuccess }, "Repayment results: $results")
            val failure = results.single { it.isFailure }.exceptionOrNull()
            assertTrue(
                generateSequence(failure) { it.cause }.any {
                    it is OptimisticLockingFailureException || it is OptimisticLockException
                },
                "The losing repayment should fail due to optimistic locking: $failure"
            )
            val savedLoan = loanRepository.findById(loanId).orElseThrow()
            assertEquals(0, BigDecimal("300.00").compareTo(savedLoan.outstandingBalance))
            assertEquals(LoanStatus.APPROVED, savedLoan.status)
            val repayments = repaymentRepository.findAllByBorrowerIdAndLoanId(borrowerId, loanId)
            assertEquals(1, repayments.size)
            assertEquals(0, BigDecimal("700.00").compareTo(repayments.single().amount))
        } finally {
            executor.shutdownNow()
            assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS))
            repaymentRepository.deleteAll(repaymentRepository.findAllByBorrowerIdAndLoanId(borrowerId, loanId))
            loanRepository.deleteById(loanId)
        }
    }
}
