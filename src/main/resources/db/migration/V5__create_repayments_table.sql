CREATE TABLE repayments (
                            id              BIGINT NOT NULL AUTO_INCREMENT,
                            borrower_id     INT NOT NULL,
                            loan_id         INT NOT NULL,
                            amount          DECIMAL(19, 2) NOT NULL,
                            channel         ENUM('CASH', 'BANK', 'M-PESA') NOT NULL,
                            transaction_id  VARCHAR(255) NULL,
                            created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                                ON UPDATE CURRENT_TIMESTAMP,

                            PRIMARY KEY (id),
                            INDEX idx_repayments_borrower_id (borrower_id),
                            INDEX idx_repayments_loan_id (loan_id),
                            INDEX idx_repayments_transaction_id (transaction_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;