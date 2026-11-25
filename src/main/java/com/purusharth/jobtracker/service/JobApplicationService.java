package com.purusharth.jobtracker.service;

import com.purusharth.jobtracker.dto.JobApplicationRequest;
import com.purusharth.jobtracker.dto.JobApplicationResponse;
import com.purusharth.jobtracker.dto.PageResponse;
import com.purusharth.jobtracker.entity.ApplicationStatus;
import com.purusharth.jobtracker.entity.JobApplication;
import com.purusharth.jobtracker.entity.User;
import com.purusharth.jobtracker.exception.ResourceNotFoundException;
import com.purusharth.jobtracker.repository.JobApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private static final Set<String> SORT_FIELDS =
            Set.of("id", "company", "role", "status", "appliedDate");

    private final JobApplicationRepository repository;

    public PageResponse<JobApplicationResponse> getAll(User user, ApplicationStatus status, String search,
                                                       int page, int size, String sortBy, String direction) {
        if (!SORT_FIELDS.contains(sortBy)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "sortBy must be one of: id, company, role, status, appliedDate");
        }
        Sort sort = "asc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), sort);
        String term = (search == null || search.isBlank()) ? null : search.trim();

        Page<JobApplication> result = repository.search(user.getId(), status, term, pageable);
        return new PageResponse<>(
                result.getContent().stream().map(JobApplicationResponse::from).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }

    public JobApplicationResponse getById(Long id, User user) {
        return JobApplicationResponse.from(find(id, user));
    }

    public JobApplicationResponse create(JobApplicationRequest request, User user) {
        JobApplication application = request.toEntity();
        application.setUser(user);
        return JobApplicationResponse.from(repository.save(application));
    }

    @Transactional
    public JobApplicationResponse update(Long id, JobApplicationRequest request, User user) {
        JobApplication existing = find(id, user);
        request.applyTo(existing);
        return JobApplicationResponse.from(repository.save(existing));
    }

    public void delete(Long id, User user) {
        repository.delete(find(id, user));
    }

    private JobApplication find(Long id, User user) {
        return repository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id " + id));
    }
}