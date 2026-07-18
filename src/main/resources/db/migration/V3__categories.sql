CREATE TABLE category (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    name VARCHAR(100) NOT NULL,
    icon VARCHAR(50),
    color VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_category_user ON category(user_id);

ALTER TABLE payment_rule ADD COLUMN category_id UUID REFERENCES category(id);
ALTER TABLE payment_instance ADD COLUMN category_id UUID REFERENCES category(id);

ALTER TABLE payment_rule DROP COLUMN category;
ALTER TABLE payment_instance DROP COLUMN category;