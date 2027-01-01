package com.hirehub.hirehub_backend.application.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hirehub.hirehub_backend.application.entity.JobApplication;
import com.hirehub.hirehub_backend.job.entity.Job;
import com.hirehub.hirehub_backend.user.entity.User;

public interface JobApplicationRepository
        extends JpaRepository<JobApplication, Long> {

    // Finds all applications submitted by a particular job seeker.
    List<JobApplication> findByApplicant(User applicant);

    // Finds all applications received for a particular job.
    List<JobApplication> findByJob(Job job);

    // Checks whether a user has already applied for a particular job.
    // Used to prevent duplicate applications.
    boolean existsByJobAndApplicant(Job job, User applicant);

    // Finds a particular application submitted by a particular user.
    Optional<JobApplication> findByIdAndApplicant(Long id, User applicant);
    
 // Counts all job applications for the admin dashboard.
    long count();
}