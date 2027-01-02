CREATE TABLE borrowers (
                           id              BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                           first_name      VARCHAR(255) NOT NULL,
                           last_name       VARCHAR(255) NOT NULL,
                           surname         VARCHAR(255) NOT NULL,
                           email           VARCHAR(255) NOT NULL,
                           phone_number    VARCHAR(255) NOT NULL,
                           address         VARCHAR(255) NOT NULL,
                           id_number       VARCHAR(255) NOT NULL,
                           date_of_birth   DATETIME(6) NOT NULL,
                           created_at      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                           updated_at      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
                           status          ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED', 'BLACKLISTED') NOT NULL DEFAULT 'ACTIVE',

                           CONSTRAINT uq_borrowers_email UNIQUE (email),
                           CONSTRAINT uq_borrowers_id_number UNIQUE (id_number)
);
