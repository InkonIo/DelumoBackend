CREATE TABLE app_setting (
    key VARCHAR(100) PRIMARY KEY,
    value VARCHAR(255) NOT NULL
);

INSERT INTO app_setting (key, value) VALUES ('default_trial_days', '7');

ALTER TABLE subscription ADD COLUMN custom_trial_days INT;