package ke.co.genio.loan_service.service

import ke.co.genio.loan_service.dto.BorrowerResponse
import ke.co.genio.loan_service.dto.CreateBorrowerRequest
import ke.co.genio.loan_service.dto.UpdateBorrowerRequest
import ke.co.genio.loan_service.entity.Borrower
import ke.co.genio.loan_service.entity.BorrowerStatus
import ke.co.genio.loan_service.exception.BorrowerNotFoundException
import ke.co.genio.loan_service.repository.BorrowerRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class BorrowerService(private val borrowerRepository: BorrowerRepository) {

    fun createBorrower(request: CreateBorrowerRequest) : BorrowerResponse {

        val borrower = Borrower(
            firstName = request.firstName,
            lastName = request.lastName,
            email = request.email,
            phoneNumber = request.phoneNumber,
            address = request.address,
            idNumber = request.idNumber,
            dateOfBirth = request.dateOfBirth,
            surname = request.surname,
            status = BorrowerStatus.ACTIVE
        )

        val savedBorrower = borrowerRepository.save(borrower)

        return BorrowerResponse(
            id = requireNotNull(savedBorrower.id),
            firstName = savedBorrower.firstName,
            lastName = savedBorrower.lastName,
            surname = savedBorrower.surname,
            email = savedBorrower.email,
            phoneNumber = savedBorrower.phoneNumber,
            address = savedBorrower.address,
            idNumber = savedBorrower.idNumber,
            dateOfBirth = savedBorrower.dateOfBirth,
            createdAt = savedBorrower.createdAt,
            updatedAt = savedBorrower.updatedAt,
            status = savedBorrower.status
        )

    }

    fun getBorrowerById(borrowerId: Long): BorrowerResponse {
        val borrower = borrowerRepository.findByIdOrNull(borrowerId) ?: throw BorrowerNotFoundException(borrowerId)

        return BorrowerResponse(
            id = requireNotNull(borrower.id),
            firstName = borrower.firstName,
            lastName = borrower.lastName,
            surname = borrower.surname,
            email = borrower.email,
            phoneNumber = borrower.phoneNumber,
            address = borrower.address,
            idNumber = borrower.idNumber,
            dateOfBirth = borrower.dateOfBirth,
            createdAt = borrower.createdAt,
            updatedAt = borrower.updatedAt,
            status = borrower.status
        )
    }

    fun updateBorrower(borrowerId: Long, request: UpdateBorrowerRequest): BorrowerResponse {
        val borrower = borrowerRepository.findByIdOrNull(borrowerId) ?: throw BorrowerNotFoundException(borrowerId)

        borrower.apply {
            firstName = request.firstName
            lastName = request.lastName
            surname = request.surname
            email = request.email
            phoneNumber = request.phoneNumber
            address = request.address
            idNumber = request.idNumber
            dateOfBirth = request.dateOfBirth
        }

        val savedBorrower = borrowerRepository.save(borrower)

        return BorrowerResponse(
            id = requireNotNull(savedBorrower.id),
            firstName = savedBorrower.firstName,
            lastName = savedBorrower.lastName,
            surname = savedBorrower.surname,
            email = savedBorrower.email,
            phoneNumber = savedBorrower.phoneNumber,
            address = savedBorrower.address,
            idNumber = savedBorrower.idNumber,
            dateOfBirth = savedBorrower.dateOfBirth,
            createdAt = savedBorrower.createdAt,
            updatedAt = savedBorrower.updatedAt,
            status = savedBorrower.status
        )
    }

    fun checkBorrowerExists(borrowerId: Long): Boolean {
        return borrowerRepository.existsById(borrowerId)
    }

    fun getBorrowerEntityById(borrowerId: Long): Borrower {
        return borrowerRepository.findByIdOrNull(borrowerId) ?: throw BorrowerNotFoundException(borrowerId)
    }
}
