package ke.co.genio.loan_service.exception

class BorrowerNotFoundException(borrowerId: Long): RuntimeException("Borrower not found with id $borrowerId") {
}