package ke.co.genio.loan_service.exception

import java.math.BigDecimal

class RepaymentExceedsOutstandingBalanceException(val repaymentAmount: BigDecimal, val outstandingBalance: BigDecimal) :
    RuntimeException("Repayment amount $repaymentAmount exceeds the outstanding balance of the loan $outstandingBalance") {
}