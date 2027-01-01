package ke.co.genio.loan_service.controller

import jakarta.validation.Valid
import ke.co.genio.loan_service.dto.CreateLoanRequest
import ke.co.genio.loan_service.dto.LoanResponse
import ke.co.genio.loan_service.service.LoanService
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.data.web.PagedModel
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/loans")
@PreAuthorize("denyAll()")
class LoanController(
    private val loanService: LoanService
) {

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_loans:write')")
    fun createLoan(@Valid @RequestBody request: CreateLoanRequest): ResponseEntity<LoanResponse> {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(loanService.createLoan(request))
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_loans:read')")
    fun getLoan(@PathVariable id: Long): ResponseEntity<LoanResponse> {
        val loanResponse = loanService.getLoan(id)
        return ResponseEntity.ok(loanResponse)
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('SCOPE_loans:write')")
    fun approveLoan(@PathVariable id: Long): ResponseEntity<LoanResponse> {
        val loanResponse = loanService.approveLoan(id)
        return ResponseEntity.ok(loanResponse)
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('SCOPE_loans:write')")
    fun rejectLoan(@PathVariable id: Long): ResponseEntity<LoanResponse> {
        val loanResponse = loanService.rejectLoan(id)
        return ResponseEntity.ok(loanResponse)
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_loans:read')")
    fun listLoansByBorrower(
        @RequestParam borrowerId: Long,
        @PageableDefault(size = 10, sort=["id"]) pageable: Pageable): ResponseEntity<Page<LoanResponse>> {
        val loans = loanService.listLoansByBorrower(borrowerId, pageable)
        return ResponseEntity.ok(loans)
    }
}