package ke.co.genio.loan_service.service

import ke.co.genio.loan_service.entity.Loan
import ke.co.genio.loan_service.entity.LoanStatus
import ke.co.genio.loan_service.exception.InvalidLoanStateException
import ke.co.genio.loan_service.repository.LoanRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import java.math.BigDecimal
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class LoanServiceTest {

    @Mock
    lateinit var loanRepository: LoanRepository

    @InjectMocks
    lateinit var loanService: LoanService

//    @Test
//    fun `test loan approval to incorrect state will return InvalidLoanStateException`() {
//        loanRepository.save(Loan(
//            id = 123L,
//            principalAmount = BigDecimal("1000.00"),
//            interestRate = BigDecimal("12.50"),
//            termInMonths = 6,
//            borrowerId = 12L,
//            status = LoanStatus.APPROVED
//        ))
//
//        given(loanRepository.findById(123L)).willReturn(
//            Optional.of(Loan(
//            id = 123L,
//            principalAmount = BigDecimal("1000.00"),
//            interestRate = BigDecimal("12.50"),
//            termInMonths = 6,
//            borrowerId = 12L,
//            status = LoanStatus.APPROVED
//        )))
//
//        assertThrows<InvalidLoanStateException> {
//            loanService.approveLoan(123L)
//        }
//
//    }
}