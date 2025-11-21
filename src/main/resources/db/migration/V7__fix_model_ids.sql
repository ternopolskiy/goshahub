-- Fix model IDs to match OpenRouter's actual model identifiers
-- Requirements: 1.1, 1.2

-- Update DeepSeek model ID
UPDATE model_info 
SET id = 'tngtech/deepseek-r1t2-chimera:free',
    name = 'DeepSeek R1T2 Chimera (Free)',
    provider = 'tngtech'
WHERE id = 'deepseek/deepseek-r1-t2-chimera';

-- Update xAI Grok model ID
UPDATE model_info 
SET id = 'x-ai/grok-4.1-fast',
    name = 'xAI Grok 4.1 Fast'
WHERE id = 'x-ai/grok-4.1-fast';

-- Update Qwen model ID
UPDATE model_info 
SET id = 'qwen/qwen3-coder:free',
    name = 'Qwen3 Coder (Free)',
    provider = 'qwen'
WHERE id = 'qwen/qwen3-coder-480b-a35b';

-- Update Z.AI GLM model ID
UPDATE model_info 
SET id = 'z-ai/glm-4.5-air:free',
    name = 'Z.AI GLM 4.5 Air (Free)',
    provider = 'z-ai'
WHERE id = 'z-ai/glm-4.5-air';

-- Update Kwaipilot model ID
UPDATE model_info 
SET id = 'kwaipilot/kat-coder-pro:free',
    name = 'Kwaipilot KAT-Coder-Pro (Free)',
    provider = 'kwaipilot'
WHERE id = 'kwaipilot/kat-coder-pro-v1';

-- Update any existing chats that reference old model IDs
UPDATE chats SET model_id = 'tngtech/deepseek-r1t2-chimera:free' WHERE model_id = 'deepseek/deepseek-r1-t2-chimera';
UPDATE chats SET model_id = 'x-ai/grok-4.1-fast' WHERE model_id = 'x-ai/grok-4.1-fast';
UPDATE chats SET model_id = 'qwen/qwen3-coder:free' WHERE model_id = 'qwen/qwen3-coder-480b-a35b';
UPDATE chats SET model_id = 'z-ai/glm-4.5-air:free' WHERE model_id = 'z-ai/glm-4.5-air';
UPDATE chats SET model_id = 'kwaipilot/kat-coder-pro:free' WHERE model_id = 'kwaipilot/kat-coder-pro-v1';
