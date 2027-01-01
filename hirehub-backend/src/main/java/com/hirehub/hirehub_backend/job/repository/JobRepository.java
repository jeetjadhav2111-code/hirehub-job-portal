
package com.hirehub.hirehub_backend.job.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.hirehub.hirehub_backend.job.entity.Job;
import com.hirehub.hirehub_backend.user.entity.User;

public interface JobRepository extends JpaRepository<Job, Long> {

    // Find all active jobs
    List<Job> findByActiveTrue();

    // Find jobs posted by a recruiter
    List<Job> findByRecruiter(User recruiter);

    // Find active jobs by title
    List<Job> findByTitleContainingIgnoreCaseAndActiveTrue(String title);

    // Find active jobs by location
    List<Job> findByLocationContainingIgnoreCaseAndActiveTrue(String location);
    
    Optional<Job> findByIdAndActiveTrue(Long id);
    
 // Searches active jobs by both job title and location.
 // Ignore case so searches work with uppercase and lowercase letters.
 List<Job> findByTitleContainingIgnoreCaseAndLocationContainingIgnoreCaseAndActiveTrue(
         String title, String location);
 
//Counts jobs based on active status.
//Used to calculate total active jobs in the admin dashboard.
long countByActiveTrue();
}
