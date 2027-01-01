
package com.hirehub.hirehub_backend.resume.entity;

import java.time.LocalDateTime;

import com.hirehub.hirehub_backend.user.entity.User;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "resumes")
@Getter
@Setter
public class Resume {

    // Unique primary key for each uploaded resume.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Original name of the uploaded PDF file.
    @Column(nullable = false)
    private String fileName;

    // Server location where the PDF file is stored.
    @Column(nullable = false, length = 500)
    private String filePath;

    // Stores the uploaded file format, such as application/pdf.
    @Column(nullable = false, length = 100)
    private String contentType;

    // Stores file size in bytes.
    @Column(nullable = false)
    private Long fileSize;

    // Identifies the job seeker who uploaded this resume.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Automatically stores the resume creation time.
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Stores the latest update time.
    private LocalDateTime updatedAt;

    // Sets timestamps before saving a new resume.
    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    // Updates timestamp whenever resume information changes.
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

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public Long getFileSize() {
		return fileSize;
	}

	public void setFileSize(Long fileSize) {
		this.fileSize = fileSize;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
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
