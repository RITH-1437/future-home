-- Installment plans and their payments
CREATE TABLE IF NOT EXISTS installments (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    house_id BIGINT NOT NULL REFERENCES houses(id) ON DELETE CASCADE,
    customization_id BIGINT,
    total_amount NUMERIC(12, 2) NOT NULL DEFAULT 0,
    paid_amount NUMERIC(12, 2) NOT NULL DEFAULT 0,
    remaining_amount NUMERIC(12, 2) NOT NULL DEFAULT 0,
    monthly_due NUMERIC(12, 2) NOT NULL DEFAULT 0,
    expiry_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_installments_user ON installments(user_id);
CREATE INDEX IF NOT EXISTS idx_installments_house ON installments(house_id);
CREATE INDEX IF NOT EXISTS idx_installments_status ON installments(status);

CREATE TABLE IF NOT EXISTS installment_payments (
    id BIGSERIAL PRIMARY KEY,
    installment_id BIGINT NOT NULL REFERENCES installments(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    amount NUMERIC(12, 2) NOT NULL,
    method VARCHAR(40) NOT NULL DEFAULT 'credit_card',
    status VARCHAR(20) NOT NULL DEFAULT 'success',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_installment_payments_installment ON installment_payments(installment_id);
CREATE INDEX IF NOT EXISTS idx_installment_payments_user ON installment_payments(user_id);
