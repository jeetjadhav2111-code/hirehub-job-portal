	
	package com.hirehub.hirehub_backend.savedjob.repository;
	
	import java.util.List;
	import java.util.Optional;
	
	import org.springframework.data.jpa.repository.JpaRepository;
	
	import com.hirehub.hirehub_backend.savedjob.entity.SavedJob;
	import com.hirehub.hirehub_backend.user.entity.User;
	
	public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {
	
	    // Find all jobs saved by a particular candidate.
	    List<SavedJob> findByUser(User user);
	
	    // Check whether the candidate has already saved this job.
	    boolean existsByUserIdAndJobId(Long userId, Long jobId);
	
	    // Find a saved job using its ID and candidate ID.
	    Optional<SavedJob> findByIdAndUserId(Long id, Long userId);
	
	    // Find a particular saved job using candidate ID and job ID.
	    Optional<SavedJob> findByUserIdAndJobId(Long userId, Long jobId);
	}
