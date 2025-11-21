-- Create token_usage table
-- Requirements: 10.1, 10.4

CREATE TABLE token_usage (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    model_id VARCHAR(100),
    token_count INTEGER NOT NULL,
    date DATE NOT NULL,
    CONSTRAINT fk_token_usage_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_token_usage_model FOREIGN KEY (model_id) REFERENCES model_info(id) ON DELETE SET NULL,
    CONSTRAINT uq_token_usage_user_model_date UNIQUE (user_id, model_id, date)
);

-- Create index on user_id for user statistics
CREATE INDEX idx_token_usage_user_id ON token_usage(user_id);

-- Create index on date for time-based queries
CREATE INDEX idx_token_usage_date ON token_usage(date DESC);

-- Create composite index for user statistics by date
CREATE INDEX idx_token_usage_user_date ON token_usage(user_id, date DESC);

-- Create index on model_id for model statistics
CREATE INDEX idx_token_usage_model_id ON token_usage(model_id);

-- Add comments
COMMENT ON TABLE token_usage IS 'Aggregated token consumption statistics per user, model, and date';
COMMENT ON COLUMN token_usage.token_count IS 'Total tokens consumed on this date';
COMMENT ON COLUMN token_usage.date IS 'Date of token usage (for daily aggregation)';
