package com.hirehub.hirehub_backend.application.service;

import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import com.hirehub.hirehub_backend.application.dto.ApplyJobRequest;
import com.hirehub.hirehub_backend.application.dto.JobApplicationResponse;
import com.hirehub.hirehub_backend.application.entity.JobApplication;
import com.hirehub.hirehub_backend.exception.DuplicateResourceException;
import com.hirehub.hirehub_backend.exception.ResourceNotFoundException;
import com.hirehub.hirehub_backend.job.entity.Job;
import com.hirehub.hirehub_backend.user.entity.User;
import com.hirehub.hirehub_backend.application.repository.JobApplicationRepository;
import com.hirehub.hirehub_backend.job.repository.JobRepository;
import com.hirehub.hirehub_backend.user.repository.UserRepository;

@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    // Constructor injection provides the repositories needed
    // to manage applications, jobs and users.
    public JobApplicationService(
            JobApplicationRepository applicationRepository,
            JobRepository jobRepository,
            UserRepository userRepository) {
    	

        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }	
    
    // Allows a logged-in job seeker to apply for an active job.
    // Transaction ensures the application is saved as one database operation.
    @Transactional
    public JobApplicationResponse applyForJob(Long jobId, ApplyJobRequest request) {

        // Get the email of the currently logged-in user from Spring Security.
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        // Find the job seeker using the authenticated email.
        User applicant = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Only users with the JOB_SEEKER role can apply for jobs.
        if (!"JOB_SEEKER".equals(applicant.getRole())) {
            throw new AccessDeniedException("Only job seekers can apply for jobs");
        }

        // Find the requested job and ensure that it is active.
        Job job = jobRepository.findByIdAndActiveTrue(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Active job not found"));

        // Prevent the same candidate from applying to the same job twice.
        if (applicationRepository.existsByJobAndApplicant(job, applicant)) {
            throw new DuplicateResourceException("You have already applied for this job");
        }

        // Create a new application and connect it with the job and applicant.
        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setApplicant(applicant);
        application.setCoverLetter(request.coverLetter());
        application.setStatus("APPLIED");

        // Save the application in the database.
        JobApplication savedApplication = applicationRepository.save(application);

        // Return application details without exposing sensitive user information.
        return new JobApplicationResponse(
                savedApplication.getId(),
                job.getId(),
                job.getTitle(),
                job.getCompanyName(),
                applicant.getId(),
                applicant.getFullName(),
                applicant.getEmail(),
                savedApplication.getCoverLetter(),
                savedApplication.getStatus(),
                savedApplication.getAppliedAt(),
                savedApplication.getUpdatedAt()
        );
    }	
    // Returns all job applications submitted by the currently logged-in user.
    @Transactional(readOnly = true)
    public java.util.List<JobApplicationResponse> getMyApplications() {

        // Get the currently logged-in user's email.
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        // Find the applicant from the database.
        User applicant = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Retrieve all applications submitted by this applicant.
        return applicationRepository.findByApplicant(applicant)
                .stream()
                .map(application -> new JobApplicationResponse(
                        application.getId(),
                        application.getJob().getId(),
                        application.getJob().getTitle(),
                        application.getJob().getCompanyName(),
                        applicant.getId(),
                        applicant.getFullName(),
                        applicant.getEmail(),
                        application.getCoverLetter(),
                        application.getStatus(),
                        application.getAppliedAt(),
                        application.getUpdatedAt()
                ))
                .toList();
    }	
    
    

 // ADMIN: Get all job applications across the platform.
 // Unlike getMyApplications(), this method does not filter by applicant.
 @Transactional(readOnly = true)
 public java.util.List<JobApplicationResponse> getAllApplicationsForAdmin() {

     return applicationRepository.findAll()
             .stream()
             .map(application -> new JobApplicationResponse(
                     application.getId(),
                     application.getJob().getId(),
                     application.getJob().getTitle(),
                     application.getJob().getCompanyName(),
                     application.getApplicant().getId(),
                     application.getApplicant().getFullName(),
                     application.getApplicant().getEmail(),
                     application.getCoverLetter(),
                     application.getStatus(),
                     application.getAppliedAt(),
                     application.getUpdatedAt()
             ))
             .toList();
 }

    
    // Returns all candidates who applied for a specific job.
    @Transactional(readOnly = true)
    public java.util.List<JobApplicationResponse> getApplicantsForJob(Long jobId) {

        // Get the currently logged-in recruiter's email.
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        // Find the recruiter from the database.
        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter not found"));

        // Find the requested job.
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        // Ensure that the recruiter can only view applicants for their own job.
        if (!job.getRecruiter().getId().equals(recruiter.getId())) {
            throw new AccessDeniedException("You cannot view applicants for another recruiter's job");
        }

        // Retrieve all applications submitted for this job.
        return applicationRepository.findByJob(job)
                .stream()
                .map(application -> new JobApplicationResponse(
                        application.getId(),
                        job.getId(),
                        job.getTitle(),
                        job.getCompanyName(),
                        application.getApplicant().getId(),
                        application.getApplicant().getFullName(),
                        application.getApplicant().getEmail(),
                        application.getCoverLetter(),
                        application.getStatus(),
                        application.getAppliedAt(),
                        application.getUpdatedAt()
                ))
                .toList();
    }
    
    // Allows the job owner to update an applicant's recruitment status.
    @Transactional
    public JobApplicationResponse updateApplicationStatus(
            Long applicationId, String newStatus) {

        // Get the currently logged-in recruiter's email.
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        // Find the recruiter from the database.
        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter not found"));

        // Find the application that needs to be updated.
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        // Get the job associated with this application.
        Job job = application.getJob();

        // Only the recruiter who owns the job can update its applications.
        if (!job.getRecruiter().getId().equals(recruiter.getId())) {
            throw new AccessDeniedException(
                    "You cannot update applications for another recruiter's job");
        }

        // Convert the supplied status to uppercase for consistent validation.
        String status = newStatus.toUpperCase();

        // Accept only the predefined application statuses.
        if (!java.util.Set.of(
                "APPLIED", "REVIEWED", "SHORTLISTED", "REJECTED", "HIRED"
        ).contains(status)) {
            throw new IllegalArgumentException("Invalid application status");
        }

        // Update and save the application status.
        application.setStatus(status);
        JobApplication updatedApplication = applicationRepository.save(application);

        // Return the updated application details.
        User applicant = updatedApplication.getApplicant();

        return new JobApplicationResponse(
                updatedApplication.getId(),
                job.getId(),
                job.getTitle(),
                job.getCompanyName(),
                applicant.getId(),
                applicant.getFullName(),
                applicant.getEmail(),
                updatedApplication.getCoverLetter(),
                updatedApplication.getStatus(),
                updatedApplication.getAppliedAt(),
                updatedApplication.getUpdatedAt()
        );
    }
    

 // ADMIN: Get complete details of a specific application.
 // Admin can inspect applications regardless of their status.
 @Transactional(readOnly = true)
 public JobApplicationResponse getApplicationByIdForAdmin(Long applicationId) {

     JobApplication application = applicationRepository.findById(applicationId)
             .orElseThrow(() ->
                     new ResourceNotFoundException(
                             "Application not found with ID: " + applicationId));

     Job job = application.getJob();
     User applicant = application.getApplicant();

     return new JobApplicationResponse(
             application.getId(),
             job.getId(),
             job.getTitle(),
             job.getCompanyName(),
             applicant.getId(),
             applicant.getFullName(),
             applicant.getEmail(),
             application.getCoverLetter(),
             application.getStatus(),
             application.getAppliedAt(),
             application.getUpdatedAt()
     );
 }

 

//ADMIN: Filter all applications by their recruitment status.
//Example: APPLIED, REVIEWED, SHORTLISTED, REJECTED or HIRED.
@Transactional(readOnly = true)
public java.util.List<JobApplicationResponse> getApplicationsByStatusForAdmin(
      String status) {

  // Normalize status to uppercase.
  String normalizedStatus = status.toUpperCase();

  // Validate the requested status.
  if (!java.util.Set.of(
          "APPLIED", "REVIEWED", "SHORTLISTED", "REJECTED", "HIRED"
  ).contains(normalizedStatus)) {
      throw new IllegalArgumentException("Invalid application status");
  }

  // Retrieve applications matching the requested status.
  return applicationRepository.findAll()
          .stream()
          .filter(application ->
                  normalizedStatus.equals(application.getStatus()))
          .map(application -> new JobApplicationResponse(
                  application.getId(),
                  application.getJob().getId(),
                  application.getJob().getTitle(),
                  application.getJob().getCompanyName(),
                  application.getApplicant().getId(),
                  application.getApplicant().getFullName(),
                  application.getApplicant().getEmail(),
                  application.getCoverLetter(),
                  application.getStatus(),
                  application.getAppliedAt(),
                  application.getUpdatedAt()
          ))
          .toList();
}

}