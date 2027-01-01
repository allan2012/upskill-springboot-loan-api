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
import java.math.BigDecimal
import java.time.LocalDateTime


@WebMvcTest(LoanController::class)
@Import(SecurityConfig::class, GlobalExceptionHandler::class)
class LoanControllerTest {

    @MockitoBean
    lateinit var loanService: LoanService

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var jwtDecoder: JwtDecoder

    @Test
    fun `should return 404 when loan does not exist`() {

        given(loanService.getLoan(999L))
            .willThrow(LoanNotFoundException(999L))

        mockMvc.perform(get("/v1/loans/999")
            .with(jwt().authorities(
                SimpleGrantedAuthority("SCOPE_loans:read")
            ))
        ).andExpect(status().isNotFound)
            .andExpect(jsonPath("$.message")
                .value(LoanNotFoundException(999L).message))
    }

//    @Test
//    fun `should return 200 when loan exists`() {
//            val loan = CreateLoanRequest(
//                principalAmount = BigDecimal("1000.00"),
//                interestRate = BigDecimal("12.50"),
//                termInMonths = 6,
//                borrowerId = 12L,
//                createdAt = LocalDateTime.now()
//            )
//
//        given(loanService.getLoan(1L)).willReturn(LoanResponse(
//            id = 1L,
//            principalAmount = loan.principalAmount,
//            interestRate = loan.interestRate,
//            termInMonths = loan.termInMonths,
//            status = LoanStatus.PENDING.toString(),
//            borrowerId = loan.borrowerId,
//            createdAt = loan.createdAt
//        ))
//
//        mockMvc.perform(get("/v1/loans/1").with(jwt().authorities(
//            SimpleGrantedAuthority("SCOPE_loans:read")
//        )))
//            .andExpect(status().isOk)
//            .andExpect(jsonPath("$.id").value(1L))
//            .andExpect(jsonPath("$.principalAmount").value(1000.00))
//            .andExpect(jsonPath("$.interestRate").value(12.50))
//            .andExpect(jsonPath("$.termInMonths").value(6))
//            .andExpect(jsonPath("$.status").value("PENDING"))
//            .andExpect(jsonPath("$.borrowerId").value(12L))
//
//    }

    @Test
    fun `should return 400 when loan id is invalid`() {
        mockMvc.perform(
            get("/v1/loans/invalid-id")
            .with(jwt().authorities(
                SimpleGrantedAuthority("SCOPE_loans:read")
            ))
        ).andExpect(status().isBadRequest)
    }

//    @Test
//    fun `should return 201 when loan is created successfully`() {
//        val loan = CreateLoanRequest(
//            principalAmount = BigDecimal("1000.00"),
//            interestRate = BigDecimal("12.50"),
//            termInMonths = 6,
//            borrowerId = 12L
//        )
//
//        given(loanService.createLoan(loan)).willReturn(LoanResponse(
//            id = 1L,
//            principalAmount = loan.principalAmount,
//            interestRate = loan.interestRate,
//            termInMonths = loan.termInMonths,
//            status = LoanStatus.PENDING.toString(),
//            borrowerId = loan.borrowerId
//        ))
//
//        mockMvc.perform(
//            post("/v1/loans")
//                .with(jwt().authorities(
//                    SimpleGrantedAuthority("SCOPE_loans:write")
//                ))
//                .contentType("application/json")
//                .content("""
//                    {
//                        "principalAmount": 1000.00,
//                        "interestRate": 12.50,
//                        "termInMonths": 6,
//                        "borrowerId": 12
//                    }
//                """.trimIndent())
//        )
//            .andExpect(status().isCreated)
//            .andExpect(jsonPath("$.id").value(1L))
//            .andExpect(jsonPath("$.principalAmount").value(1000.00))
//            .andExpect(jsonPath("$.interestRate").value(12.50))
//            .andExpect(jsonPath("$.termInMonths").value(6))
//            .andExpect(jsonPath("$.status").value("PENDING"))
//            .andExpect(jsonPath("$.borrowerId").value(12L))
//    }

//    @Test
//    fun `should return 400 when loan creation request is invalid`() {
//        mockMvc.perform(
//          post("/v1/loans")
//              .with(jwt().authorities(
//                  SimpleGrantedAuthority("SCOPE_loans:write")
//              ))
//                .contentType(MediaType.APPLICATION_JSON)
//                .content("""
//                    {
//                        "principalAmount": 5.00,
//                        "interestRate": 150.00,
//                        "termInMonths": 0,
//                        "borrowerId": -1
//                    }
//                """.trimIndent())
//        )
//            .andExpect(status().isBadRequest)
//            .andExpect(jsonPath("$.message").value("Validation failed"))
//            .andExpect(jsonPath("$.errors").isArray)
//            .andExpect(jsonPath("$.errors[?(@.principalAmount)]").exists())
//            .andExpect(jsonPath("$.errors[?(@.interestRate)]").exists())
//            .andExpect(jsonPath("$.errors[?(@.termInMonths)]").exists())
//            .andExpect(jsonPath("$.errors[?(@.borrowerId)]").exists())
//    }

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