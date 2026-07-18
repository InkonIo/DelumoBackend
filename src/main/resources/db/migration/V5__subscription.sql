CREATE TABLE subscription (
    user_id UUID PRIMARY KEY REFERENCES users(id),
    status VARCHAR(20) NOT NULL DEFAULT 'TRIAL',
    trial_ends_at TIMESTAMP NOT NULL,
    current_period_end TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);