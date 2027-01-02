package ke.co.genio.loan_service.exception

class DuplicateTransactionException(transactionId: String, channel: String)
    : RuntimeException ("Duplicate transaction ID: $transactionId for channel: $channel")
