package com.purusharth.jobtracker.dto;

import com.purusharth.jobtracker.entity.ApplicationStatus;

import java.util.Map;

public record DashboardResponse(
        long total,
        Map<ApplicationStatus, Long> byStatus,
        long appliedLast7Days
) {}