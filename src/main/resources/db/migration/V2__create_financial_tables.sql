CREATE TABLE IF NOT EXISTS customers (
    id UUID PRIMARY KEY,
    serial_number_identification VARCHAR(100) NOT NULL UNIQUE,
    customer_name VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS balances (
    id UUID PRIMARY KEY,
    balance_value NUMERIC(38, 2) NOT NULL,
    customer_id UUID NOT NULL UNIQUE,
    CONSTRAINT fk_balances_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers (id)
);

CREATE TABLE IF NOT EXISTS transactions (
    id UUID PRIMARY KEY,
    category VARCHAR(255) NOT NULL,
    establishment VARCHAR(255) NOT NULL,
    transaction_value NUMERIC(38, 2) NOT NULL,
    effective_date TIMESTAMP(6) NOT NULL,
    customer_id UUID NOT NULL,
    CONSTRAINT fk_transactions_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers (id)
);