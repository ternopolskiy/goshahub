-- Create messages table
-- Requirements: 4.1, 4.3, 5.2

CREATE TABLE messages (
    id BIGSERIAL PRIMARY KEY,
    chat_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('USER', 'ASSISTANT')),
    content TEXT NOT NULL,
    token_count INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_messages_chat FOREIGN KEY (chat_id) REFERENCES chats(id) ON DELETE CASCADE
);

-- Create index on chat_id for faster message retrieval
CREATE INDEX idx_messages_chat_id ON messages(chat_id);

-- Create index on created_at for chronological ordering
CREATE INDEX idx_messages_created_at ON messages(created_at);

-- Create composite index for chat messages ordered by time
CREATE INDEX idx_messages_chat_created ON messages(chat_id, created_at);

-- Add comments
COMMENT ON TABLE messages IS 'Stores individual messages in chat conversations';
COMMENT ON COLUMN messages.role IS 'Message sender: USER (human) or ASSISTANT (LLM)';
COMMENT ON COLUMN messages.token_count IS 'Number of tokens consumed by this message (from OpenRouter API)';
