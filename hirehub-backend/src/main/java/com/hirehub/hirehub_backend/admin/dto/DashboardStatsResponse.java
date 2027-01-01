package com.hirehub.hirehub_backend.admin.dto;

public class DashboardStatsResponse {

    private long totalUsers;
    private long totalJobSeekers;
    private long totalRecruiters;
    private long totalJobs;
    private long activeJobs;
    private long totalApplications;
    private long totalCompanies;

    // Constructor: receives all seven dashboard statistics.
    public DashboardStatsResponse(
            long totalUsers,
            long totalJobSeekers,
            long totalRecruiters,
            long totalJobs,
            long activeJobs,
            long totalApplications,
            long totalCompanies) {

        this.totalUsers = totalUsers;
        this.totalJobSeekers = totalJobSeekers;
        this.totalRecruiters = totalRecruiters;
        this.totalJobs = totalJobs;
        this.activeJobs = activeJobs;
        this.totalApplications = totalApplications;
        this.totalCompanies = totalCompanies;
    }

    // Getters for JSON response generation.
    public long getTotalUsers() { return totalUsers; }
    public long getTotalJobSeekers() { return totalJobSeekers; }
    public long getTotalRecruiters() { return totalRecruiters; }
    public long getTotalJobs() { return totalJobs; }
    public long getActiveJobs() { return activeJobs; }
    public long getTotalApplications() { return totalApplications; }
    public long getTotalCompanies() { return totalCompanies; }
}