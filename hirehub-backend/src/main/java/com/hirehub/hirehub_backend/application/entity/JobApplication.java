package com.hirehub.hirehub_backend.application.entity;

import java.time.LocalDateTime;

import com.hirehub.hirehub_backend.job.entity.Job;
import com.hirehub.hirehub_backend.user.entity.User;

import jakarta.persistence.*;

@Entity
@Table(
    name = "job_applications",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_job_applicant",
            columnNames = {"job_id", "applicant_id"}
        )
    }
)
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Job for which the candidate is applying.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    // User who submitted the job application.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id", nullable = false)
    private User applicant;

    // Optional message submitted by the candidate.
    @Column(columnDefinition = "TEXT")
    private String coverLetter;

    // Tracks the current application status.
    @Column(nullable = false, length = 30)
    private String status = "APPLIED";

    private LocalDateTime appliedAt;

    private LocalDateTime updatedAt;

    // Automatically sets timestamps before saving a new application.
    @PrePersist
    protected void onCreate() {
        appliedAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    // Automatically updates the timestamp when an application changes.
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public JobApplication() {
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Job getJob() {
		return job;
	}

	public void setJob(Job job) {
		this.job = job;
	}

	public User getApplicant() {
		return applicant;
	}

	public void setApplicant(User applicant) {
		this.applicant = applicant;
	}

	public String getCoverLetter() {
		return coverLetter;
	}

	public void setCoverLetter(String coverLetter) {
		this.coverLetter = coverLetter;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getAppliedAt() {
		return appliedAt;
	}

	public void setAppliedAt(LocalDateTime appliedAt) {
		this.appliedAt = appliedAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

    // Generate getters and setters using:
    // Alt + Shift + S → Generate Getters and Setters
}