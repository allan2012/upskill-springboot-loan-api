package ke.co.genio.loan_service.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Past
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import ke.co.genio.loan_service.entity.BorrowerStatus
import java.io.Serializable
import java.time.LocalDate

data class UpdateBorrowerRequest(

    @field:Size(
        min = 3,
        max = 255,
        message = "First name must be between 3 and 255 characters"
    )
    @field:Pattern(
        regexp = ".*\\S.*",
        message = "First name cannot be blank"
    )
    val firstName: String,

    @field:Size(
        min = 2,
        max = 255,
        message = "Last name must be between 2 and 255 characters"
    )
    @field:Pattern(
        regexp = ".*\\S.*",
        message = "Last name cannot be blank"
    )
    val lastName: String,

    @field:Size(
        min = 2,
        max = 255,
        message = "Surname must be between 2 and 255 characters"
    )
    @field:Pattern(
        regexp = ".*\\S.*",
        message = "Surname cannot be blank"
    )
    val surname: String,

    @field:Email(message = "Please provide a valid email address")
    @field:Size(
        min = 1,
        max = 255,
        message = "Email address must be between 1 and 255 characters"
    )
    val email: String,

    @field:Pattern(
        regexp = "^\\+254[17]\\d{8}$",
        message = "Phone number must be a valid Kenyan mobile number in the format +254718009763"
    )
    val phoneNumber: String,

    @field:Size(
        min = 3,
        max = 255,
        message = "Address must be between 3 and 255 characters"
    )
    @field:Pattern(
        regexp = ".*\\S.*",
        message = "Address cannot be blank"
    )
    val address: String,

    @field:Size(
        min = 1,
        max = 50,
        message = "ID number must be between 1 and 50 characters"
    )
    @field:Pattern(
        regexp = ".*\\S.*",
        message = "ID number cannot be blank"
    )
    val idNumber: String,

    @field:Past(message = "Date of birth must be in the past")
    val dateOfBirth: LocalDate,

    val status: BorrowerStatus

) : Serializable