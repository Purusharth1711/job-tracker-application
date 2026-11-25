package com.purusharth.jobtracker.controller;

import com.purusharth.jobtracker.dto.DashboardResponse;
import com.purusharth.jobtracker.entity.User;
import com.purusharth.jobtracker.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService service;

    @GetMapping
    public DashboardResponse summary(@AuthenticationPrincipal User user) {
        return service.getSummary(user);
    }
}