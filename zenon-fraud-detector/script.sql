CREATE TABLE IF NOT EXISTS TRANSACTIONS (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    step INT NOT NULL,
    type VARCHAR(20) NOT NULL,
    amount DECIMAL(20,2) NOT NULL,
    name_orig VARCHAR(50) NOT NULL,
    old_balance_orig DECIMAL(20,2),
    new_balance_orig DECIMAL(20,2),
    name_dest VARCHAR(50) NOT NULL,
    old_balance_dest DECIMAL(20,2),
    new_balance_dest DECIMAL(20,2),
    is_fraud TINYINT(1) DEFAULT 0,
    is_flagged_fraud TINYINT(1) DEFAULT 0
);