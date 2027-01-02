package ke.co.genio.loan_service.service

import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service

@Service
class NotificationService(private val emailService: EmailService) {

    @Async
    fun sendLoanApprovedEmail(to: String, subject: String, body: String) {
        emailService.sendText(to, subject, body)
    }
}