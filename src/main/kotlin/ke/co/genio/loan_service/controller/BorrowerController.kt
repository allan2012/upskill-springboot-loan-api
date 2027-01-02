package ke.co.genio.loan_service.controller

import ke.co.genio.loan_service.dto.BorrowerResponse
import ke.co.genio.loan_service.dto.CreateBorrowerRequest
import ke.co.genio.loan_service.dto.UpdateBorrowerRequest
import ke.co.genio.loan_service.service.BorrowerService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping

@RestController
@RequestMapping("/borrowers")
@PreAuthorize("DenyAll")
class BorrowerController(private val borrowerService: BorrowerService) {

    @PostMapping
    @PreAuthorize("hasScope('borrowers:write')")
    fun createBorrower(request: CreateBorrowerRequest): ResponseEntity<BorrowerResponse> {
        val borrowerResponse = borrowerService.createBorrower(request)
        return ResponseEntity.ok(borrowerResponse)
    }

    @GetMapping("/{borrowerId}")
    @PreAuthorize("hasScope('borrowers:read')")
    fun getBorrowerById(@PathVariable borrowerId: Long): ResponseEntity<BorrowerResponse> {
        val borrowerResponse = borrowerService.getBorrowerById(borrowerId)
        return ResponseEntity.ok(borrowerResponse)
    }

    @PutMapping("/{borrowerId}")
    @PreAuthorize("hasScope('borrowers:write')")
    fun updateBorrower(@PathVariable borrowerId: Long, request: UpdateBorrowerRequest): ResponseEntity<BorrowerResponse> {
        val borrowerResponse = borrowerService.updateBorrower(borrowerId, request)
        return ResponseEntity.ok(borrowerResponse)
    }
}
