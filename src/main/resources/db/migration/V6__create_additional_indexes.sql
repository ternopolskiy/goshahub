-- Create additional performance indexes
-- Requirements: Performance optimization

-- Composite index for active users
CREATE INDEX idx_users_enabled_role ON users(enabled, role) WHERE enabled = true;

-- Index for chat search by user and activity
CREATE INDEX idx_chats_user_activity ON chats(user_id, last_activity_at DESC);

-- Index for message count per chat (for statistics)
CREATE INDEX idx_messages_chat_role ON messages(chat_id, role);

-- Index for recent messages (sorted by creation date)
-- Note: Partial index with CURRENT_DATE is not possible in PostgreSQL as it's not IMMUTABLE
CREATE INDEX idx_messages_recent ON messages(created_at DESC);

-- Index for token usage aggregation queries
CREATE INDEX idx_token_usage_aggregation ON token_usage(date, model_id, token_count);

-- Add comments
COMMENT ON INDEX idx_users_enabled_role IS 'Optimizes queries for active users by role';
COMMENT ON INDEX idx_chats_user_activity IS 'Optimizes user chat list queries ordered by activity';
COMMENT ON INDEX idx_messages_chat_role IS 'Optimizes message count queries by role';
COMMENT ON INDEX idx_messages_recent IS 'Optimizes queries for recent messages';
COMMENT ON INDEX idx_token_usage_aggregation IS 'Optimizes token usage statistics aggregation';
