
package com.hirehub.hirehub_backend.company.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hirehub.hirehub_backend.company.entity.Company;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    // Checks whether a company email is already registered.
    boolean existsByEmailIgnoreCase(String email);

    // Finds a company using its registered email.
    Optional<Company> findByEmailIgnoreCase(String email);

    // Gets all companies registered by a particular recruiter.
    List<Company> findByRecruiterId(Long recruiterId);

    // Finds companies by name without case sensitivity.
    List<Company> findByNameContainingIgnoreCase(String name);
    
    
    long count();
}
