package com.hirehub.hirehub_backend.admin.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import com.hirehub.hirehub_backend.admin.dto.DashboardStatsResponse;
import com.hirehub.hirehub_backend.admin.service.AdminDashboardService;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')") // Only ADMIN users can access dashboard APIs.
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    public AdminDashboardController(AdminDashboardService adminDashboardService) {
        this.adminDashboardService = adminDashboardService;
    }

    // Returns all dashboard statistics in one API response.
    @GetMapping("/stats")
    public DashboardStatsResponse getDashboardStats() {
        return adminDashboardService.getDashboardStats();
    }
}