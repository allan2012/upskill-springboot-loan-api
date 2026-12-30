package ke.co.genio.loan_service.exception

class LoanNotFoundException(id: Long) : RuntimeException("Loan with ID $id not found")