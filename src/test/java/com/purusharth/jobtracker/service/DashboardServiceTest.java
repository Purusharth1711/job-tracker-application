package com.purusharth.jobtracker.service;

import com.purusharth.jobtracker.dto.DashboardResponse;
import com.purusharth.jobtracker.entity.ApplicationStatus;
import com.purusharth.jobtracker.entity.User;
import com.purusharth.jobtracker.repository.JobApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private JobApplicationRepository repository;

    @InjectMocks
    private DashboardService service;

    @Test
    void getSummary_fillsMissingStatusesWithZero_andSumsTotal() {
        User user = new User();
        user.setId(1L);
        List<Object[]> rows = List.of(
                new Object[]{ApplicationStatus.APPLIED, 2L},
                new Object[]{ApplicationStatus.OFFER, 1L});
        when(repository.countByStatus(1L)).thenReturn(rows);
        when(repository.countByUserIdAndAppliedDateGreaterThanEqual(eq(1L), any(LocalDate.class)))
                .thenReturn(1L);

        DashboardResponse summary = service.getSummary(user);

        assertThat(summary.total()).isEqualTo(3L);
        assertThat(summary.byStatus())
                .containsEntry(ApplicationStatus.APPLIED, 2L)
                .containsEntry(ApplicationStatus.OFFER, 1L)
                .containsEntry(ApplicationStatus.REJECTED, 0L);
        assertThat(summary.appliedLast7Days()).isEqualTo(1L);
    }
}