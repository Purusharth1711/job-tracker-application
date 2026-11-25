package com.purusharth.jobtracker.dto;

import com.purusharth.jobtracker.entity.ApplicationStatus;
import com.purusharth.jobtracker.entity.JobApplication;

import java.time.LocalDate;

public record JobApplicationResponse(
        Long id,
        String company,
        String role,
        String jobLink,
        String location,
        ApplicationStatus status,
        LocalDate appliedDate,
        String notes
) {
    public static JobApplicationResponse from(JobApplication a) {
        return new JobApplicationResponse(
                a.getId(), a.getCompany(), a.getRole(), a.getJobLink(),
                a.getLocation(), a.getStatus(), a.getAppliedDate(), a.getNotes());
    }
}