package ke.co.genio.loan_service.controller

import jakarta.validation.Valid
import ke.co.genio.loan_service.dto.CreateLoanRequest
import ke.co.genio.loan_service.dto.LoanResponse
import ke.co.genio.loan_service.service.LoanService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/loans")
class LoanController(
    private val loanService: LoanService
) {

    @PostMapping
    fun createLoan(@Valid @RequestBody request: CreateLoanRequest): ResponseEntity<LoanResponse> {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(loanService.createLoan(request))
    }

    @GetMapping("/{id}")
    fun getLoan(@PathVariable id: Long): ResponseEntity<LoanResponse> {
        val loanResponse = loanService.getLoan(id)
        return ResponseEntity.ok(loanResponse)
    }

    @PostMapping("/{id}/approve")
    fun approveLoan(@PathVariable id: Long): ResponseEntity<LoanResponse> {
        val loanResponse = loanService.approveLoan(id)
        return ResponseEntity.ok(loanResponse)
    }
}