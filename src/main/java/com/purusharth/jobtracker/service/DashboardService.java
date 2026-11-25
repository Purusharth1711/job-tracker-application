package com.purusharth.jobtracker.service;

import com.purusharth.jobtracker.dto.DashboardResponse;
import com.purusharth.jobtracker.entity.ApplicationStatus;
import com.purusharth.jobtracker.entity.User;
import com.purusharth.jobtracker.repository.JobApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final JobApplicationRepository repository;

    public DashboardResponse getSummary(User user) {
        Map<ApplicationStatus, Long> byStatus = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus status : ApplicationStatus.values()) {
            byStatus.put(status, 0L);
        }

        long total = 0;
        for (Object[] row : repository.countByStatus(user.getId())) {
            long count = ((Number) row[1]).longValue();
            byStatus.put((ApplicationStatus) row[0], count);
            total += count;
        }

        long last7Days = repository.countByUserIdAndAppliedDateGreaterThanEqual(
                user.getId(), LocalDate.now().minusDays(7));

        return new DashboardResponse(total, byStatus, last7Days);
    }
}