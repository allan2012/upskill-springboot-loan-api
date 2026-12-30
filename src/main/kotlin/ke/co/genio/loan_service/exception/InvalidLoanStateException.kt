package ke.co.genio.loan_service.exception

class InvalidLoanStateException(loanId: Long, currentState: String, attemptedAction: String
) : RuntimeException("Cannot perform action '$attemptedAction' on loan with ID $loanId in state '$currentState'") {
}