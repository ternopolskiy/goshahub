-- Create model_info table
-- Requirements: 9.1, 9.4

CREATE TABLE model_info (
    id VARCHAR(100) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    provider VARCHAR(100),
    priority INTEGER NOT NULL DEFAULT 0,
    enabled BOOLEAN NOT NULL DEFAULT true,
    last_synced_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create index on priority for ordering models
CREATE INDEX idx_model_info_priority ON model_info(priority DESC);

-- Create index on enabled for filtering active models
CREATE INDEX idx_model_info_enabled ON model_info(enabled);

-- Create composite index for enabled models ordered by priority
CREATE INDEX idx_model_info_enabled_priority ON model_info(enabled, priority DESC);

-- Add comments
COMMENT ON TABLE model_info IS 'Stores information about available LLM models from OpenRouter';
COMMENT ON COLUMN model_info.id IS 'OpenRouter model identifier (e.g., "deepseek/deepseek-r1")';
COMMENT ON COLUMN model_info.priority IS 'Display order priority (higher = shown first)';
COMMENT ON COLUMN model_info.enabled IS 'Whether model is available for new chats';
COMMENT ON COLUMN model_info.last_synced_at IS 'Last time model info was fetched from OpenRouter';

-- Insert initial models from API keys
INSERT INTO model_info (id, name, description, provider, priority, enabled) VALUES
('deepseek/deepseek-r1-t2-chimera', 'DeepSeek R1T2 Chimera', 'DeepSeek reasoning model', 'DeepSeek', 100, true),
('x-ai/grok-4.1-fast', 'xAI Grok 4.1 Fast', 'Fast Grok model from xAI', 'xAI', 90, true),
('qwen/qwen3-coder-480b-a35b', 'Qwen3 Coder 480B A35B', 'Large coding model from Qwen', 'Qwen', 80, true),
('z-ai/glm-4.5-air', 'Z.AI GLM 4.5 Air', 'Lightweight GLM model', 'Z.AI', 70, true),
('kwaipilot/kat-coder-pro-v1', 'Kwaipilot KAT-Coder-Pro V1', 'Professional coding assistant', 'Kwaipilot', 60, true);
