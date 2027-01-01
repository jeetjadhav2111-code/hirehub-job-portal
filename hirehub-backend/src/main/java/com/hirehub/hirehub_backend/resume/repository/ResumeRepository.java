
package com.hirehub.hirehub_backend.resume.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hirehub.hirehub_backend.resume.entity.Resume;
import com.hirehub.hirehub_backend.user.entity.User;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    // Retrieves all resumes uploaded by a particular job seeker.
    List<Resume> findByUser(User user);

    // Finds one resume belonging to a particular job seeker.
    Optional<Resume> findByIdAndUser(Long id, User user);

    // Checks whether a user already has a resume with this file name.
    boolean existsByFileNameAndUser(String fileName, User user);
}
