-- Create chats table
-- Requirements: 3.1, 3.2, 3.4

CREATE TABLE chats (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(255),
    model_id VARCHAR(100) NOT NULL,
    system_prompt TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_activity_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chats_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create index on user_id for faster user chat queries
CREATE INDEX idx_chats_user_id ON chats(user_id);

-- Create index on last_activity_at for ordering chats
CREATE INDEX idx_chats_last_activity ON chats(last_activity_at DESC);

-- Create index on model_id for model-based queries
CREATE INDEX idx_chats_model_id ON chats(model_id);

-- Add comments
COMMENT ON TABLE chats IS 'Stores chat sessions between users and LLM models';
COMMENT ON COLUMN chats.model_id IS 'OpenRouter model identifier';
COMMENT ON COLUMN chats.system_prompt IS 'Optional custom system prompt for the model';
COMMENT ON COLUMN chats.last_activity_at IS 'Timestamp of last message in chat, used for ordering';
