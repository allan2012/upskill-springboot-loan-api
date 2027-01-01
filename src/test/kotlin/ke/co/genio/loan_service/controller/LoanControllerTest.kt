package ke.co.genio.loan_service.controller

import ke.co.genio.loan_service.config.SecurityConfig
import ke.co.genio.loan_service.dto.CreateLoanRequest
import ke.co.genio.loan_service.dto.LoanResponse
import ke.co.genio.loan_service.entity.LoanStatus
import ke.co.genio.loan_service.exception.GlobalExceptionHandler
import ke.co.genio.loan_service.exception.LoanNotFoundException
import ke.co.genio.loan_service.service.LoanService
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import tools.jackson.databind.ObjectMapper
import java.math.BigDecimal
import java.time.LocalDate


@WebMvcTest(LoanController::class)
@Import(SecurityConfig::class, GlobalExceptionHandler::class)
class LoanControllerTest {

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockitoBean
    lateinit var loanService: LoanService

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var jwtDecoder: JwtDecoder

    @Test
    fun `should return 404 when loan does not exist`() {

        given(loanService.getLoan(999L)).willThrow(LoanNotFoundException(999L))

        mockMvc.perform(get("/v1/loans/999")
            .with(jwt().authorities(
                SimpleGrantedAuthority("SCOPE_loans:read")
            ))
        ).andExpect(status().isNotFound)
            .andExpect(jsonPath("$.message").value(LoanNotFoundException(999L).message))
    }

    @Test
    fun `should return 200 when loan exists`() {
            val loan = CreateLoanRequest(
                principalAmount = BigDecimal("1000.00"),
                interestRate = BigDecimal("0.15"),
                termInMonths = 6,
                borrowerId = 12L
            )

        given(loanService.getLoan(1L)).willReturn(LoanResponse(
            id = 1L,
            principalAmount = loan.principalAmount,
            interestRate = loan.interestRate,
            termInMonths = loan.termInMonths,
            status = LoanStatus.PENDING.toString(),
            borrowerId = loan.borrowerId,
            outstandingBalance = loan.principalAmount,
            dueDate = LocalDate.now().plusMonths(loan.termInMonths.toLong()),
            totalAmount = loan.principalAmount.add(loan.principalAmount.multiply(loan.interestRate))
        ))

        mockMvc.perform(get("/v1/loans/1").with(jwt().authorities(
            SimpleGrantedAuthority("SCOPE_loans:read")
        )))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.principalAmount").value(1000.00))
            .andExpect(jsonPath("$.interestRate").value(0.15))
            .andExpect(jsonPath("$.termInMonths").value(6))
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.borrowerId").value(12L))
            .andExpect(jsonPath("$.outstandingBalance").value(1000.00))
            .andExpect(jsonPath("$.dueDate").value(LocalDate.now().plusMonths(6).toString()))
            .andExpect(jsonPath("$.totalAmount").value(loan.principalAmount.add(loan.principalAmount.multiply(loan.interestRate)).toDouble()))
    }

    @Test
    fun `should return 400 when loan id is invalid`() {
        mockMvc.perform(
            get("/v1/loans/invalid-id")
            .with(jwt().authorities(
                SimpleGrantedAuthority("SCOPE_loans:read")
            ))
        ).andExpect(status().isBadRequest)
    }

    @Test
    fun `should return 201 when loan is created successfully`() {

        val loanCreationRequest = CreateLoanRequest(
            principalAmount = BigDecimal("1000.00"),
            interestRate = BigDecimal("0.15"),
            termInMonths = 6,
            borrowerId = 12L
        )

        given(loanService.createLoan(loanCreationRequest)).willReturn(
            LoanResponse(
                id = 1L,
                principalAmount = loanCreationRequest.principalAmount,
                interestRate = loanCreationRequest.interestRate,
                termInMonths = loanCreationRequest.termInMonths,
                borrowerId = loanCreationRequest.borrowerId,
                status = LoanStatus.PENDING.name,
                totalAmount = loanCreationRequest.principalAmount.add(loanCreationRequest.principalAmount.multiply(loanCreationRequest.interestRate)),
                outstandingBalance = loanCreationRequest.principalAmount.add(loanCreationRequest.principalAmount.multiply(loanCreationRequest.interestRate)),
                dueDate = LocalDate.now().plusMonths(loanCreationRequest.termInMonths.toLong())
            )
        )

        mockMvc.perform(post("/v1/loans")
                .with(jwt().authorities(SimpleGrantedAuthority("SCOPE_loans:write")))
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(loanCreationRequest))
        ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.principalAmount").value(loanCreationRequest.principalAmount.toDouble()))
            .andExpect(jsonPath("$.interestRate").value(loanCreationRequest.interestRate.toDouble()))
            .andExpect(jsonPath("$.termInMonths").value(loanCreationRequest.termInMonths))
            .andExpect(jsonPath("$.borrowerId").value(loanCreationRequest.borrowerId))
            .andExpect(jsonPath("$.status").value(LoanStatus.PENDING.name))
            .andExpect(jsonPath("$.totalAmount").value(
                loanCreationRequest.principalAmount.add(loanCreationRequest.principalAmount.multiply(loanCreationRequest.interestRate)).toDouble()))
            .andExpect(jsonPath("$.outstandingBalance").value(
                loanCreationRequest.principalAmount.add(loanCreationRequest.principalAmount.multiply(loanCreationRequest.interestRate)).toDouble()
            ))
    }

    @Test
    fun `should return 400 when loan creation request is invalid`() {
        mockMvc.perform(
          post("/v1/loans")
              .with(jwt().authorities(
                  SimpleGrantedAuthority("SCOPE_loans:write")
              ))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "principalAmount": 5.00,
                        "interestRate": 150.00,
                        "termInMonths": 0,
                        "borrowerId": -1
                    }
                """.trimIndent())
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.errors").isArray)
            .andExpect(jsonPath("$.errors[?(@.principalAmount)]").exists())
            .andExpect(jsonPath("$.errors[?(@.interestRate)]").exists())
            .andExpect(jsonPath("$.errors[?(@.termInMonths)]").exists())
            .andExpect(jsonPath("$.errors[?(@.borrowerId)]").exists())
    }

    @Test
    fun `should return 401 when no JWT token is provided`() {
        mockMvc.perform(get("/v1/loans/1"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `should return 403 when the scope is missing for reading loans`() {
        mockMvc.perform(get("/v1/loans/1")
            .with(jwt().authorities(
                SimpleGrantedAuthority("SCOPE_loans:write")
            ))
        ).andExpect(status().isForbidden)
    }

}