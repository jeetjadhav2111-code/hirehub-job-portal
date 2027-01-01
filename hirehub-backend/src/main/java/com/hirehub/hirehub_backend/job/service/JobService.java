package com.hirehub.hirehub_backend.job.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hirehub.hirehub_backend.job.dto.CreateJobRequest;
import com.hirehub.hirehub_backend.job.dto.JobResponse;
import com.hirehub.hirehub_backend.job.entity.Job;
import com.hirehub.hirehub_backend.job.repository.JobRepository;
import com.hirehub.hirehub_backend.user.entity.User;
import com.hirehub.hirehub_backend.user.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import com.hirehub.hirehub_backend.job.dto.UpdateJobRequest;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public JobService(
            JobRepository jobRepository,
            UserRepository userRepository) {

        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    // Create a job posted by the authenticated recruiter
    @Transactional
    public JobResponse createJob(CreateJobRequest request, String recruiterEmail) {

        // Find recruiter using authenticated email
        User recruiter = userRepository.findByEmail(recruiterEmail)
                .orElseThrow(() -> new IllegalArgumentException("Recruiter not found"));

        // Validate salary range
        if (request.salaryMax().compareTo(request.salaryMin()) < 0) {
            throw new IllegalArgumentException(
                    "Maximum salary must be greater than or equal to minimum salary");
        }

        // Create Job entity
        Job job = new Job();

        job.setTitle(request.title());
        job.setDescription(request.description());
        job.setCompanyName(request.companyName());
        job.setLocation(request.location());
        job.setEmploymentType(request.employmentType());
        job.setSalaryMin(request.salaryMin());
        job.setSalaryMax(request.salaryMax());
        job.setExperienceLevel(request.experienceLevel());
        job.setActive(true);
        job.setRecruiter(recruiter);

        // Save job in database
        Job savedJob = jobRepository.save(job);

        // Convert entity into response DTO
        return new JobResponse(
                savedJob.getId(),
                savedJob.getTitle(),
                savedJob.getDescription(),
                savedJob.getCompanyName(),
                savedJob.getLocation(),
                savedJob.getEmploymentType(),
                savedJob.getSalaryMin(),
                savedJob.getSalaryMax(),
                savedJob.getExperienceLevel(),
                savedJob.isActive(),
                recruiter.getId(),
                recruiter.getFullName(),
                savedJob.getCreatedAt(),
                savedJob.getUpdatedAt()
        );
    }
    
    
 // Get all active jobs
    @Transactional(readOnly = true)
    public java.util.List<JobResponse> getAllActiveJobs() {

        return jobRepository.findByActiveTrue()
                .stream()
                .map(job -> new JobResponse(
                        job.getId(),
                        job.getTitle(),
                        job.getDescription(),
                        job.getCompanyName(),
                        job.getLocation(),
                        job.getEmploymentType(),
                        job.getSalaryMin(),
                        job.getSalaryMax(),
                        job.getExperienceLevel(),
                        job.isActive(),
                        job.getRecruiter().getId(),
                        job.getRecruiter().getFullName(),
                        job.getCreatedAt(),
                        job.getUpdatedAt()
                ))
                .toList();
    }
    
 // Get job details by ID
    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found with ID: " + id));

        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getDescription(),
                job.getCompanyName(),
                job.getLocation(),
                job.getEmploymentType(),
                job.getSalaryMin(),
                job.getSalaryMax(),
                job.getExperienceLevel(),
                job.isActive(),
                job.getRecruiter().getId(),
                job.getRecruiter().getFullName(),
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
    }
    
    
 // Get all jobs posted by a recruiter
    @Transactional(readOnly = true)
    public java.util.List<JobResponse> getRecruiterJobs(String recruiterEmail) {

        User recruiter = userRepository.findByEmail(recruiterEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Recruiter not found"));

        return jobRepository.findByRecruiter(recruiter)
                .stream()
                .map(job -> new JobResponse(
                        job.getId(),
                        job.getTitle(),
                        job.getDescription(),
                        job.getCompanyName(),
                        job.getLocation(),
                        job.getEmploymentType(),
                        job.getSalaryMin(),
                        job.getSalaryMax(),
                        job.getExperienceLevel(),
                        job.isActive(),
                        recruiter.getId(),
                        recruiter.getFullName(),
                        job.getCreatedAt(),
                        job.getUpdatedAt()
                ))
                .toList();
    }
    
    
    
 // Search active jobs by title
    @Transactional(readOnly = true)
    public java.util.List<JobResponse> searchJobsByTitle(String title) {

        return jobRepository.findByTitleContainingIgnoreCaseAndActiveTrue(title)
                .stream()
                .map(job -> new JobResponse(
                        job.getId(),
                        job.getTitle(),
                        job.getDescription(),
                        job.getCompanyName(),
                        job.getLocation(),
                        job.getEmploymentType(),
                        job.getSalaryMin(),
                        job.getSalaryMax(),
                        job.getExperienceLevel(),
                        job.isActive(),
                        job.getRecruiter().getId(),
                        job.getRecruiter().getFullName(),
                        job.getCreatedAt(),
                        job.getUpdatedAt()
                ))
                .toList();
    }
    
    
 // ADMIN: Get all jobs, including active and inactive jobs.
 // findAll() returns every job stored in the database.
 @Transactional(readOnly = true)
 public java.util.List<JobResponse> getAllJobsForAdmin() {

     return jobRepository.findAll()
             .stream()
             .map(job -> new JobResponse(
                     job.getId(),
                     job.getTitle(),
                     job.getDescription(),
                     job.getCompanyName(),
                     job.getLocation(),
                     job.getEmploymentType(),
                     job.getSalaryMin(),
                     job.getSalaryMax(),
                     job.getExperienceLevel(),
                     job.isActive(),
                     job.getRecruiter().getId(),
                     job.getRecruiter().getFullName(),
                     job.getCreatedAt(),
                     job.getUpdatedAt()
             ))
             .toList();
 }
 
 
 
//ADMIN: Get job details by ID, including inactive jobs.
//Unlike the public job details method, this does not filter by active status.
@Transactional(readOnly = true)
public JobResponse getJobByIdForAdmin(Long id) {

  Job job = jobRepository.findById(id)
          .orElseThrow(() ->
                  new IllegalArgumentException(
                          "Job not found with ID: " + id));

  return new JobResponse(
          job.getId(),
          job.getTitle(),
          job.getDescription(),
          job.getCompanyName(),
          job.getLocation(),
          job.getEmploymentType(),
          job.getSalaryMin(),
          job.getSalaryMax(),
          job.getExperienceLevel(),
          job.isActive(),
          job.getRecruiter().getId(),
          job.getRecruiter().getFullName(),
          job.getCreatedAt(),
          job.getUpdatedAt()
  );
}


//RECRUITER: Update complete details of their own job
@Transactional
public JobResponse updateJob(
     Long id,
     UpdateJobRequest request,
     String recruiterEmail) {

 // Find the job using its ID
 Job job = jobRepository.findById(id)
         .orElseThrow(() ->
                 new IllegalArgumentException("Job not found with ID: " + id));

 // Check whether the logged-in recruiter owns this job
 if (!job.getRecruiter().getEmail().equals(recruiterEmail)) {
     throw new AccessDeniedException(
             "You are not authorized to update this job");
 }

 // Validate salary range
 if (request.salaryMax().compareTo(request.salaryMin()) < 0) {
     throw new IllegalArgumentException(
             "Maximum salary must be greater than or equal to minimum salary");
 }

 // Update job details
 job.setTitle(request.title());
 job.setDescription(request.description());
 job.setCompanyName(request.companyName());
 job.setLocation(request.location());
 job.setEmploymentType(request.employmentType());
 job.setSalaryMin(request.salaryMin());
 job.setSalaryMax(request.salaryMax());
 job.setExperienceLevel(request.experienceLevel());

 // Save updated job
 Job updatedJob = jobRepository.save(job);

 // Return updated job information
 return new JobResponse(
         updatedJob.getId(),
         updatedJob.getTitle(),
         updatedJob.getDescription(),
         updatedJob.getCompanyName(),
         updatedJob.getLocation(),
         updatedJob.getEmploymentType(),
         updatedJob.getSalaryMin(),
         updatedJob.getSalaryMax(),
         updatedJob.getExperienceLevel(),
         updatedJob.isActive(),
         updatedJob.getRecruiter().getId(),
         updatedJob.getRecruiter().getFullName(),
         updatedJob.getCreatedAt(),
         updatedJob.getUpdatedAt()
 );
}


//ADMIN: Activate or deactivate a job.
//Inactive jobs will not appear in public active-job listings.
@Transactional
public JobResponse updateJobStatus(Long id, boolean active) {

 Job job = jobRepository.findById(id)
         .orElseThrow(() ->
                 new IllegalArgumentException(
                         "Job not found with ID: " + id));

 // Update job status.
 job.setActive(active);

 // Save updated job.
 Job updatedJob = jobRepository.save(job);

 return new JobResponse(
         updatedJob.getId(),
         updatedJob.getTitle(),
         updatedJob.getDescription(),
         updatedJob.getCompanyName(),
         updatedJob.getLocation(),
         updatedJob.getEmploymentType(),
         updatedJob.getSalaryMin(),
         updatedJob.getSalaryMax(),
         updatedJob.getExperienceLevel(),
         updatedJob.isActive(),
         updatedJob.getRecruiter().getId(),
         updatedJob.getRecruiter().getFullName(),
         updatedJob.getCreatedAt(),
         updatedJob.getUpdatedAt()
 );
}
 
    
 // Search active jobs by location
    @Transactional(readOnly = true)
    public java.util.List<JobResponse> searchJobsByLocation(String location) {

        return jobRepository.findByLocationContainingIgnoreCaseAndActiveTrue(location)
                .stream()
                .map(job -> new JobResponse(
                        job.getId(),
                        job.getTitle(),
                        job.getDescription(),
                        job.getCompanyName(),
                        job.getLocation(),
                        job.getEmploymentType(),
                        job.getSalaryMin(),
                        job.getSalaryMax(),
                        job.getExperienceLevel(),
                        job.isActive(),
                        job.getRecruiter().getId(),
                        job.getRecruiter().getFullName(),
                        job.getCreatedAt(),
                        job.getUpdatedAt()
                ))
                .toList();
    }
    
    
    
}