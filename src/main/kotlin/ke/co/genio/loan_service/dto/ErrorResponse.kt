package ke.co.genio.loan_service.dto

data class ErrorResponse(
    val status: Int,
    val message: String? = null,
    val errors: List<Map<String, String>>? = null
)