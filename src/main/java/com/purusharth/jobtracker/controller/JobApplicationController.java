package com.purusharth.jobtracker.controller;

import com.purusharth.jobtracker.dto.JobApplicationRequest;
import com.purusharth.jobtracker.dto.JobApplicationResponse;
import com.purusharth.jobtracker.dto.PageResponse;
import com.purusharth.jobtracker.entity.ApplicationStatus;
import com.purusharth.jobtracker.entity.User;
import com.purusharth.jobtracker.service.JobApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class JobApplicationController {

    private final JobApplicationService service;

    @GetMapping
    public PageResponse<JobApplicationResponse> getAll(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return service.getAll(user, status, search, page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public JobApplicationResponse getOne(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return service.getById(id, user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobApplicationResponse create(@Valid @RequestBody JobApplicationRequest request,
                                         @AuthenticationPrincipal User user) {
        return service.create(request, user);
    }

    @PutMapping("/{id}")
    public JobApplicationResponse update(@PathVariable Long id,
                                         @Valid @RequestBody JobApplicationRequest request,
                                         @AuthenticationPrincipal User user) {
        return service.update(id, request, user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        service.delete(id, user);
    }
}