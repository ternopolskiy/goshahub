package com.goshahub.adapter.web.dto;

public record SystemStatistics(
    long totalUsers,
    long activeUsers,
    long newUsersToday,
    long totalChats,
    long totalMessages,
    long totalTokensUsed
) {}
