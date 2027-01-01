
package com.hirehub.hirehub_backend.savedjob.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hirehub.hirehub_backend.exception.ResourceNotFoundException;
import com.hirehub.hirehub_backend.job.entity.Job;
import com.hirehub.hirehub_backend.job.repository.JobRepository;
import com.hirehub.hirehub_backend.savedjob.dto.SavedJobResponse;
import com.hirehub.hirehub_backend.savedjob.entity.SavedJob;
import com.hirehub.hirehub_backend.savedjob.repository.SavedJobRepository;
import com.hirehub.hirehub_backend.user.entity.User;
import com.hirehub.hirehub_backend.user.repository.UserRepository;

@Service
public class SavedJobService {

    private final SavedJobRepository savedJobRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public SavedJobService(
            SavedJobRepository savedJobRepository,
            JobRepository jobRepository,
            UserRepository userRepository) {

        this.savedJobRepository = savedJobRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    // Get the currently authenticated candidate.
    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    // Save a job for the current candidate.
    @Transactional
    public SavedJobResponse saveJob(Long jobId) {

        User user = getCurrentUser();

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Job not found"));

        // Prevent saving the same job twice.
        if (savedJobRepository.existsByUserIdAndJobId(
                user.getId(), jobId)) {

            throw new IllegalArgumentException("Job already saved");
        }

        SavedJob savedJob = new SavedJob();
        savedJob.setUser(user);
        savedJob.setJob(job);

        SavedJob saved = savedJobRepository.save(savedJob);

        return mapToResponse(saved);
    }

    // Get all saved jobs belonging to the current candidate.
    @Transactional(readOnly = true)
    public List<SavedJobResponse> getMySavedJobs() {

        User user = getCurrentUser();

        return savedJobRepository.findByUser(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Remove a saved job belonging to the current candidate.
    @Transactional
    public void removeSavedJob(Long savedJobId) {

        User user = getCurrentUser();

        SavedJob savedJob = savedJobRepository
                .findByIdAndUserId(savedJobId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Saved job not found"));

        savedJobRepository.delete(savedJob);
    }

    // Convert entity data into a response DTO.
    private SavedJobResponse mapToResponse(SavedJob savedJob) {

        Job job = savedJob.getJob();

        return new SavedJobResponse(
                savedJob.getId(),
                job.getId(),
                job.getTitle(),
                job.getCompanyName(),
                job.getLocation(),
                job.getEmploymentType(),
                job.getSalaryMin(),
                job.getSalaryMax(),
                savedJob.getSavedAt()
        );
    }
    
    // ADMIN: Retrieve all saved-job records.
    @Transactional(readOnly = true)
    public List<SavedJobResponse> getAllSavedJobsForAdmin() {

        return savedJobRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ADMIN: Retrieve one saved-job record by ID.
    @Transactional(readOnly = true)
    public SavedJobResponse getSavedJobByIdForAdmin(Long id) {

        SavedJob savedJob = savedJobRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Saved job not found"));

        return mapToResponse(savedJob);
    }

    // ADMIN: Retrieve all jobs saved by a particular user.
    @Transactional(readOnly = true)
    public List<SavedJobResponse> getSavedJobsByUserForAdmin(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("User not found"));

        return savedJobRepository.findByUser(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ADMIN: Remove a saved-job record by ID.
    @Transactional
    public void removeSavedJobForAdmin(Long id) {

        SavedJob savedJob = savedJobRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Saved job not found"));

        savedJobRepository.delete(savedJob);
    }
}
