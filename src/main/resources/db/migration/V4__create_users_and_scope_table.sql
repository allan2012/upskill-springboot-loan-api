CREATE TABLE users (
                       id              BIGINT NOT NULL AUTO_INCREMENT,
                       email           VARCHAR(255) NOT NULL,
                       password_hash   VARCHAR(255) NOT NULL,
                       status          ENUM('PENDING', 'ACTIVE', 'SUSPENDED', 'DELETED')
                    NOT NULL DEFAULT 'PENDING',
                       created_at      TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                       updated_at      TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                           ON UPDATE CURRENT_TIMESTAMP(6),

                       PRIMARY KEY (id),
                       UNIQUE KEY uq_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE user_scopes (
                             user_id         BIGINT NOT NULL,
                             scope           VARCHAR(100) NOT NULL,

                             PRIMARY KEY (user_id, scope)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;