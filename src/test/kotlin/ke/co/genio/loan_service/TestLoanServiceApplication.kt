package ke.co.genio.loan_service

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
	fromApplication<LoanServiceApplication>().with(TestcontainersConfiguration::class).run(*args)
}
