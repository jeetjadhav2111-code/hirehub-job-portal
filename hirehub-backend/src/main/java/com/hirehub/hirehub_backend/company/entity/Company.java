
package com.hirehub.hirehub_backend.company.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "companies")
@Getter
@Setter
public class Company {

    // Unique primary key for every company.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Official company name; cannot be null.
    @Column(nullable = false, length = 150)
    private String name;

    // Unique company email to prevent duplicate registrations.
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // Company's official website.
    @Column(length = 255)
    private String website;

    // Industry in which the company operates.
    @Column(length = 100)
    private String industry;

    // Company's physical location.
    @Column(length = 150)
    private String location;

    // Short description of the company.
    @Column(length = 2000)
    private String description;

    // Recruiter who owns and manages this company.
    @Column(name = "recruiter_id", nullable = false)
    private Long recruiterId;

    // Stores when the company record is created.
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Stores the latest company record update time.
    private LocalDateTime updatedAt;

    // Automatically sets timestamps before inserting a company.
    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    // Automatically updates the timestamp when company details change.
    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getWebsite() {
		return website;
	}

	public void setWebsite(String website) {
		this.website = website;
	}

	public String getIndustry() {
		return industry;
	}

	public void setIndustry(String industry) {
		this.industry = industry;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Long getRecruiterId() {
		return recruiterId;
	}

	public void setRecruiterId(Long recruiterId) {
		this.recruiterId = recruiterId;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
    
    
    
}
