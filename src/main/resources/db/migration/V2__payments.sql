CREATE TABLE payment_rule (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    name VARCHAR(255) NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    category VARCHAR(20) NOT NULL,
    repeat_type VARCHAR(10) NOT NULL,
    repeat_day INT,
    start_date DATE NOT NULL,
    reminder_offset VARCHAR(20) NOT NULL DEFAULT 'ONE_DAY',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE payment_instance (
    id UUID PRIMARY KEY,
    rule_id UUID REFERENCES payment_rule(id),
    user_id UUID NOT NULL REFERENCES users(id),
    name VARCHAR(255) NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    category VARCHAR(20) NOT NULL,
    due_date DATE NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_payment_instance_user_date ON payment_instance(user_id, due_date);
CREATE INDEX idx_payment_rule_user ON payment_rule(user_id);