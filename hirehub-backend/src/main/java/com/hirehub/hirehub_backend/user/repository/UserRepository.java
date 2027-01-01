
package com.hirehub.hirehub_backend.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hirehub.hirehub_backend.user.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
 // Counts all users having the specified role.
 // Used to calculate job-seeker and recruiter statistics.
 long countByRole(String role);
}
