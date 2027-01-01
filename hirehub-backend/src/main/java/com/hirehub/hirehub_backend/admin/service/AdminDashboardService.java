package com.hirehub.hirehub_backend.admin.service;

import org.springframework.stereotype.Service;

import com.hirehub.hirehub_backend.admin.dto.DashboardStatsResponse;
import com.hirehub.hirehub_backend.user.repository.UserRepository;
import com.hirehub.hirehub_backend.job.repository.JobRepository;
import com.hirehub.hirehub_backend.application.repository.JobApplicationRepository;
import com.hirehub.hirehub_backend.company.repository.CompanyRepository;

@Service
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final CompanyRepository companyRepository;

    public AdminDashboardService(
            UserRepository userRepository,
            JobRepository jobRepository,
            JobApplicationRepository applicationRepository,
            CompanyRepository companyRepository) {

        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.companyRepository = companyRepository;
    }

    // Collects all dashboard statistics in one response.
    public DashboardStatsResponse getDashboardStats() {

        return new DashboardStatsResponse(
                userRepository.count(),
                userRepository.countByRole("JOB_SEEKER"),
                userRepository.countByRole("RECRUITER"),
                jobRepository.count(),
                jobRepository.countByActiveTrue(),
                applicationRepository.count(),
                companyRepository.count()
        );
    }
}