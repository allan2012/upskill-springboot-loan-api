package ke.co.genio.loan_service.exception

import ke.co.genio.loan_service.dto.ErrorResponse
import org.slf4j.LoggerFactory
import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.authorization.AuthorizationDeniedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class GlobalExceptionHandler : ResponseEntityExceptionHandler() {

    private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(LoanNotFoundException::class)
    fun handleLoanNotFoundException(ex: LoanNotFoundException): ResponseEntity<ErrorResponse> {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse(
            status = HttpStatus.NOT_FOUND.value(),
            message = ex.message
        ))
    }

    @ExceptionHandler(InvalidCredentialsException::class)
    fun handleInvalidCredentialsException(ex: InvalidCredentialsException): ResponseEntity<ErrorResponse> {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ErrorResponse(
            status = HttpStatus.UNAUTHORIZED.value(),
            message = ex.message
        ))
    }

    @ExceptionHandler(RepaymentExceedsOutstandingBalanceException::class)
    fun handleRepaymentExceedsOutstandingBalanceException(ex: RepaymentExceedsOutstandingBalanceException): ResponseEntity<ErrorResponse> {

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(ErrorResponse(
            status = HttpStatus.UNPROCESSABLE_CONTENT.value(),
            message = ex.message
        ))
    }

    /**
     * Handle validation errors for @Valid annotated request bodies.
     */
    override fun handleMethodArgumentNotValid(ex: MethodArgumentNotValidException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest): ResponseEntity<Any> {

        val errors = ex.bindingResult.fieldErrors.map {
            mapOf(it.field to it.defaultMessage.orEmpty())
        }

        val response = ErrorResponse(
            status = status.value(),
            message = "Validation failed",
            errors = errors
        )

        return ResponseEntity(response, headers, status)
    }

    /**
     * Handle malformed JSON requests.
     */
    override fun handleHttpMessageNotReadable(ex: HttpMessageNotReadableException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest): ResponseEntity<Any> {

        val response = ErrorResponse(
            status = status.value(),
            message = "Malformed JSON request"
        )

        return ResponseEntity(response, headers, status)
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ResponseEntity<ErrorResponse> {

        return ResponseEntity.internalServerError().body(ErrorResponse(
            status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
            message = "An unexpected error occurred"
        ))
    }

    @ExceptionHandler(InvalidLoanStateException::class)
    fun handleInvalidLoanStateException(ex: InvalidLoanStateException): ResponseEntity<ErrorResponse> {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse(
            status = HttpStatus.CONFLICT.value(),
            message = ex.message
        ))
    }

    @ExceptionHandler(AuthorizationDeniedException::class)
    fun handleAuthorizationDeniedException(ex: AuthorizationDeniedException): ResponseEntity<ErrorResponse> {

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorResponse(
            status = HttpStatus.FORBIDDEN.value(),
            message = ex.message
        ))
    }

    @ExceptionHandler(DuplicateTransactionException::class)
    fun handleDuplicateTransactionException(ex: DuplicateTransactionException): ResponseEntity<ErrorResponse> {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse(
            status = HttpStatus.CONFLICT.value(),
            message = ex.message
        ))
    }

    @ExceptionHandler(OptimisticLockingFailureException::class)
    fun handleOptimisticLockingException(ex: OptimisticLockingFailureException): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(
                ErrorResponse(
                    status = HttpStatus.CONFLICT.value(),
                    message = "Loan was modified by another request. Please retry."
                )
            )
    }

    @ExceptionHandler(BorrowerNotFoundException::class)
    fun handleBorrowerNotFoundException(ex: BorrowerNotFoundException): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(
                ErrorResponse(
                    status = HttpStatus.NOT_FOUND.value(),
                    message = ex.message
                )
            )
    }
}