ALTER TABLE loans
    ADD COLUMN total_amount DECIMAL(19, 2) NOT NULL DEFAULT 0.00
    AFTER principal_amount,
    ADD COLUMN due_date DATE NULL
        AFTER term_months;