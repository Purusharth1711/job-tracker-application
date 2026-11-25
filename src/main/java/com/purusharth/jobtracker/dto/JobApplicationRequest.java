package com.purusharth.jobtracker.dto;

import com.purusharth.jobtracker.entity.ApplicationStatus;
import com.purusharth.jobtracker.entity.JobApplication;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record JobApplicationRequest(
        @NotBlank(message = "Company is required")
        @Size(max = 150, message = "Company must be at most 150 characters")
        String company,

        @NotBlank(message = "Role is required")
        @Size(max = 150, message = "Role must be at most 150 characters")
        String role,

        @Size(max = 255, message = "Job link must be at most 255 characters")
        String jobLink,

        @Size(max = 150, message = "Location must be at most 150 characters")
        String location,

        ApplicationStatus status,

        @PastOrPresent(message = "Applied date cannot be in the future")
        LocalDate appliedDate,

        @Size(max = 1000, message = "Notes must be at most 1000 characters")
        String notes
) {
    public JobApplication toEntity() {
        JobApplication a = new JobApplication();
        applyTo(a);
        return a;
    }

    public void applyTo(JobApplication a) {
        a.setCompany(company);
        a.setRole(role);
        a.setJobLink(jobLink);
        a.setLocation(location);
        if (status != null) {
            a.setStatus(status);
        }
        a.setAppliedDate(appliedDate);
        a.setNotes(notes);
    }
}