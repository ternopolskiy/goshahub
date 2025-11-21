package com.goshahub.adapter.web.dto;

public record ModelUsageStatistics(
    String modelId,
    String modelName,
    long requestCount,
    long totalTokens,
    double averageTokensPerRequest
) {}
