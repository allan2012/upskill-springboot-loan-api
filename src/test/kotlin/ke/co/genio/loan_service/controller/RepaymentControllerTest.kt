package ke.co.genio.loan_service.controller

import ke.co.genio.loan_service.config.SecurityConfig
import ke.co.genio.loan_service.dto.RepaymentRequest
import ke.co.genio.loan_service.entity.LoanStatus
import ke.co.genio.loan_service.exception.GlobalExceptionHandler
import ke.co.genio.loan_service.service.RepaymentService
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import java.math.BigDecimal
import ke.co.genio.loan_service.entity.RepaymentChannel
import ke.co.genio.loan_service.exception.InvalidLoanStateException
import ke.co.genio.loan_service.exception.LoanNotFoundException
import ke.co.genio.loan_service.exception.RepaymentExceedsOutstandingBalanceException
import org.mockito.BDDMockito.given
import org.springframework.http.MediaType
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import tools.jackson.databind.ObjectMapper


@WebMvcTest(RepaymentController::class)
@Import(SecurityConfig::class, GlobalExceptionHandler::class)
class RepaymentControllerTest {

    @MockitoBean
    lateinit var repaymentService: RepaymentService

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @MockitoBean
    lateinit var jwtDecoder: JwtDecoder

    val testRepaymentRequest = RepaymentRequest(
        loanId = 1L,
        amount = BigDecimal("100.00"),
        channel = RepaymentChannel.`M-PESA`
    )

    @Test
    fun `should return 404 when loan not found`() {

        given (repaymentService.createRepayment(testRepaymentRequest))
            .willThrow(LoanNotFoundException(999L))


        mockMvc.perform(post("/v1/repayments")
                .with(jwt().authorities(
                    SimpleGrantedAuthority("SCOPE_repayments:write"))
                )
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRepaymentRequest))
        )
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.message")
                .value(LoanNotFoundException(999L).message))
    }

    @Test
    fun `should return 422 when repayment exceeds outstanding balance`() {

        given(repaymentService.createRepayment(testRepaymentRequest))
            .willThrow(
                RepaymentExceedsOutstandingBalanceException(
                    testRepaymentRequest.amount,
                    BigDecimal("50.00")
                )
            )

        mockMvc.perform(post("/v1/repayments")
            .with(jwt().authorities(
                SimpleGrantedAuthority("SCOPE_repayments:write"))
            )
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(testRepaymentRequest))
        ).andExpect(status().isUnprocessableContent)
            .andExpect(jsonPath("$.message")
                .value(
                    RepaymentExceedsOutstandingBalanceException(
                        testRepaymentRequest.amount,
                        BigDecimal("50.00")
                    ).message
                )
            )
    }

    @Test
    fun `should return 409 when loan state is invalid`() {

        given(repaymentService.createRepayment(testRepaymentRequest))
            .willThrow(
                InvalidLoanStateException(
                    testRepaymentRequest.loanId,
                    LoanStatus.REJECTED.name,
                    "REPAYMENT"
                )
            )

        mockMvc.perform(post("/v1/repayments")
            .with(jwt().authorities(
                SimpleGrantedAuthority("SCOPE_repayments:write"))
            )
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(testRepaymentRequest))
        ).andExpect(status().isConflict)
            .andExpect(jsonPath("$.message")
                .value(InvalidLoanStateException(
                        testRepaymentRequest.loanId,
                        LoanStatus.REJECTED.name,
                        "REPAYMENT"
                    ).message
                )
            )
    }

    @Test
    fun `should return 200 when repayment is created successfully`() {

        mockMvc.perform(post("/v1/repayments")
            .with(jwt().authorities(SimpleGrantedAuthority("SCOPE_repayments:write")))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(testRepaymentRequest))
        )
            .andExpect(status().isOk())
    }

}