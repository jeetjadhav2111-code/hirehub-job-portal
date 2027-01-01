
package com.hirehub.hirehub_backend.jobalert.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hirehub.hirehub_backend.jobalert.entity.JobAlert;
import com.hirehub.hirehub_backend.user.entity.User;

public interface JobAlertRepository extends JpaRepository<JobAlert, Long> {

    // Find all alerts created by a candidate.
    List<JobAlert> findByUser(User user);

    // Find one alert belonging to a specific candidate.
    Optional<JobAlert> findByIdAndUserId(Long id, Long userId);

    // Find only active alerts belonging to a candidate.
    List<JobAlert> findByUserAndActiveTrue(User user);
    
 // Find all job alerts from all candidates.
    List<JobAlert> findAllByOrderByCreatedAtDesc();

    // Find all job alerts created by a specific candidate.
    List<JobAlert> findByUserId(Long userId);

    // Find all active job alerts.
    List<JobAlert> findByActiveTrue();
}
