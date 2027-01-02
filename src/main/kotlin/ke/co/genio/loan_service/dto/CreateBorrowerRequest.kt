package ke.co.genio.loan_service.dto

import jakarta.validation.constraints.*
import java.io.Serializable
import java.time.LocalDate

data class CreateBorrowerRequest(

    @field:NotBlank(message = "First name is required")
    @field:Size(
        min = 3,
        max = 255,
        message = "First name must be between 3 and 255 characters"
    )
    val firstName: String,

    @field:Size(
        max = 255,
        message = "Last name must not exceed 255 characters"
    )
    val lastName: String,

    @field:Size(
        max = 255,
        message = "Surname must not exceed 255 characters"
    )
    val surname: String,

    @field:NotBlank(message = "Email address is required")
    @field:Email(message = "Please provide a valid email address")
    @field:Size(
        max = 255,
        message = "Email address must not exceed 255 characters"
    )
    val email: String,

    @field:NotBlank(message = "Phone number is required")
    @field:Pattern(
        regexp = "^\\+254[17]\\d{8}$",
        message = "Phone number must be a valid Kenyan mobile number in the format +254718009763"
    )
    val phoneNumber: String,

    @field:NotBlank(message = "Address is required")
    @field:Size(
        max = 255,
        message = "Address must not exceed 255 characters"
    )
    val address: String,

    @field:NotBlank(message = "ID number is required")
    @field:Size(
        max = 50,
        message = "ID number must not exceed 50 characters"
    )
    val idNumber: String,

    @field:Past(message = "Date of birth must be in the past")
    val dateOfBirth: LocalDate

) : Serializable