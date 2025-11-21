package com.goshahub.adapter.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateChatRequest(
        @NotBlank(message = "Model ID is required")
        String modelId,

        String title,

        String systemPrompt
) {}
