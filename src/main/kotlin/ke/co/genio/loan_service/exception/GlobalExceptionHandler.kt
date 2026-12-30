package ke.co.genio.loan_service.exception

import ke.co.genio.loan_service.dto.ErrorResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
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

        val response = ErrorResponse(
            status = HttpStatus.NOT_FOUND.value(),
            message = ex.message
        )

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response)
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

        log.error("An unexpected error occurred", ex)

        val response = ErrorResponse(
            status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
            message = "An unexpected error occurred"
        )

        return ResponseEntity.internalServerError().body(response)
    }

    @ExceptionHandler(InvalidLoanStateException::class)
    fun handleInvalidLoanStateException(ex: InvalidLoanStateException): ResponseEntity<ErrorResponse> {
        val response = ErrorResponse(
            status = HttpStatus.CONFLICT.value(),
            message = ex.message
        )

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response)
    }
}