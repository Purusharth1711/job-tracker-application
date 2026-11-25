package com.purusharth.jobtracker.service;

import com.purusharth.jobtracker.dto.JobApplicationRequest;
import com.purusharth.jobtracker.dto.JobApplicationResponse;
import com.purusharth.jobtracker.dto.PageResponse;
import com.purusharth.jobtracker.entity.ApplicationStatus;
import com.purusharth.jobtracker.entity.JobApplication;
import com.purusharth.jobtracker.entity.User;
import com.purusharth.jobtracker.exception.ResourceNotFoundException;
import com.purusharth.jobtracker.repository.JobApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    private JobApplicationRepository repository;

    @InjectMocks
    private JobApplicationService service;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
    }

    private JobApplication application(Long id, String company) {
        JobApplication a = new JobApplication();
        a.setId(id);
        a.setCompany(company);
        a.setRole("Developer");
        a.setStatus(ApplicationStatus.APPLIED);
        a.setUser(user);
        return a;
    }

    @Test
    void create_savesApplicationOwnedByUser() {
        JobApplicationRequest request = new JobApplicationRequest(
                "TCS", "Developer", null, null, ApplicationStatus.APPLIED, null, null);
        when(repository.save(any(JobApplication.class))).thenAnswer(invocation -> {
            JobApplication saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        JobApplicationResponse response = service.create(request, user);

        ArgumentCaptor<JobApplication> captor = ArgumentCaptor.forClass(JobApplication.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getUser()).isSameAs(user);
        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.company()).isEqualTo("TCS");
    }

    @Test
    void getById_returnsApplication_whenOwnedByUser() {
        when(repository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.of(application(5L, "Infosys")));

        JobApplicationResponse response = service.getById(5L, user);

        assertThat(response.company()).isEqualTo("Infosys");
    }

    @Test
    void getById_throwsNotFound_whenMissingOrOwnedBySomeoneElse() {
        when(repository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L, user))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Application not found with id 99");
    }

    @Test
    void update_changesTheFields() {
        JobApplication existing = application(5L, "TCS");
        when(repository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        JobApplicationRequest request = new JobApplicationRequest(
                "TCS", "Senior Developer", null, "Kolkata", ApplicationStatus.INTERVIEW, null, "Round 2");

        JobApplicationResponse response = service.update(5L, request, user);

        assertThat(response.role()).isEqualTo("Senior Developer");
        assertThat(response.status()).isEqualTo(ApplicationStatus.INTERVIEW);
        assertThat(response.location()).isEqualTo("Kolkata");
    }

    @Test
    void delete_removesTheApplication() {
        JobApplication existing = application(5L, "TCS");
        when(repository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.of(existing));

        service.delete(5L, user);

        verify(repository).delete(existing);
    }

    @Test
    void getAll_rejectsUnknownSortField() {
        assertThatThrownBy(() -> service.getAll(user, null, null, 0, 10, "password", "asc"))
                .isInstanceOf(ResponseStatusException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void getAll_treatsBlankSearchAsNone_andCapsPageSize() {
        Page<JobApplication> page = new PageImpl<>(List.of(application(1L, "TCS")));
        when(repository.search(eq(1L), isNull(), isNull(), any(Pageable.class))).thenReturn(page);

        PageResponse<JobApplicationResponse> result = service.getAll(user, null, "   ", 0, 500, "id", "desc");

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).search(eq(1L), isNull(), isNull(), captor.capture());
        assertThat(captor.getValue().getPageSize()).isEqualTo(50);
        assertThat(result.content()).hasSize(1);
    }
}