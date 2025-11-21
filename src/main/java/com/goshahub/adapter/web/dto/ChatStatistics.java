package com.goshahub.adapter.web.dto;

import java.time.LocalDateTime;

public record ChatStatistics(
    Long chatId,
    String title,
    String username,
    String modelId,
    long messageCount,
    LocalDateTime lastActivity
) {}
