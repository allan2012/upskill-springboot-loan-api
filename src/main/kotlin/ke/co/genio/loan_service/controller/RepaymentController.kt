package ke.co.genio.loan_service.controller

import jakarta.validation.Valid
import ke.co.genio.loan_service.dto.RepaymentRequest
import ke.co.genio.loan_service.dto.RepaymentResponse
import ke.co.genio.loan_service.service.RepaymentService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/repayments")
@PreAuthorize("denyAll()")
class RepaymentController(private val repaymentService: RepaymentService) {

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_repayments:write')")
    fun createLoanRepayment(@Valid @RequestBody repayment: RepaymentRequest): ResponseEntity<RepaymentResponse> {
        return ResponseEntity.ok(repaymentService.createRepayment(repayment))
    }
}