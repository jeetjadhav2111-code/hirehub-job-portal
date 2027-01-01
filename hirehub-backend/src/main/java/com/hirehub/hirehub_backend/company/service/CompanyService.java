
package com.hirehub.hirehub_backend.company.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.hirehub.hirehub_backend.company.dto.CompanyResponse;
import com.hirehub.hirehub_backend.company.dto.CreateCompanyRequest;
import com.hirehub.hirehub_backend.company.dto.UpdateCompanyRequest;
import com.hirehub.hirehub_backend.company.entity.Company;
import com.hirehub.hirehub_backend.company.repository.CompanyRepository;
import com.hirehub.hirehub_backend.exception.DuplicateResourceException;
import com.hirehub.hirehub_backend.exception.ResourceNotFoundException;
import com.hirehub.hirehub_backend.user.entity.User;
import com.hirehub.hirehub_backend.user.repository.UserRepository;

@Service
public class CompanyService {
	
	

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    // Constructor injection provides the required repositories.
    public CompanyService(CompanyRepository companyRepository,
                          UserRepository userRepository) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
    }

    // Gets the currently authenticated recruiter's database record.
    private User getCurrentRecruiter() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Recruiter not found"));
    }

    // Converts a Company entity into a safe API response DTO.
    private CompanyResponse mapToResponse(Company company) {

        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getEmail(),
                company.getWebsite(),
                company.getIndustry(),
                company.getLocation(),
                company.getDescription(),
                company.getRecruiterId(),
                company.getCreatedAt(),
                company.getUpdatedAt()
        );
    }

    // Registers a company under the currently authenticated recruiter.
    @Transactional
    public CompanyResponse createCompany(CreateCompanyRequest request) {

        User recruiter = getCurrentRecruiter();

        if (companyRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException(
                    "Company email already exists");
        }

        Company company = new Company();

        company.setName(request.name());
        company.setEmail(request.email());
        company.setWebsite(request.website());
        company.setIndustry(request.industry());
        company.setLocation(request.location());
        company.setDescription(request.description());

        // Assigns ownership from the authenticated user, not request data.
        company.setRecruiterId(recruiter.getId());

        Company savedCompany = companyRepository.save(company);

        return mapToResponse(savedCompany);
    }

    // Returns only companies belonging to the logged-in recruiter.
    @Transactional(readOnly = true)
    public List<CompanyResponse> getMyCompanies() {

        User recruiter = getCurrentRecruiter();

        return companyRepository.findByRecruiterId(recruiter.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Retrieves one company after checking recruiter ownership.
    @Transactional(readOnly = true)
    public CompanyResponse getCompanyById(Long companyId) {

        User recruiter = getCurrentRecruiter();

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Company not found"));

        if (!company.getRecruiterId().equals(recruiter.getId())) {
            throw new AccessDeniedException(
                    "You cannot access another recruiter's company");
        }

        return mapToResponse(company);
    }

    // Updates only the non-null fields supplied in the request.
    @Transactional
    public CompanyResponse updateCompany(
            Long companyId, UpdateCompanyRequest request) {

        User recruiter = getCurrentRecruiter();

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Company not found"));

        if (!company.getRecruiterId().equals(recruiter.getId())) {
            throw new AccessDeniedException(
                    "You cannot update another recruiter's company");
        }

        // Checks whether the new email belongs to another company.
        if (StringUtils.hasText(request.email())
                && !company.getEmail().equalsIgnoreCase(request.email())
                && companyRepository.existsByEmailIgnoreCase(request.email())) {

            throw new DuplicateResourceException(
                    "Company email already exists");
        }

        if (request.name() != null) {
            company.setName(request.name());
        }

        if (request.email() != null) {
            company.setEmail(request.email());
        }

        if (request.website() != null) {
            company.setWebsite(request.website());
        }

        if (request.industry() != null) {
            company.setIndustry(request.industry());
        }

        if (request.location() != null) {
            company.setLocation(request.location());
        }

        if (request.description() != null) {
            company.setDescription(request.description());
        }

        return mapToResponse(companyRepository.save(company));
    }

    // Deletes a company only when the authenticated recruiter owns it.
    @Transactional
    public void deleteCompany(Long companyId) {

        User recruiter = getCurrentRecruiter();

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Company not found"));

        if (!company.getRecruiterId().equals(recruiter.getId())) {
            throw new AccessDeniedException(
                    "You cannot delete another recruiter's company");
        }

        companyRepository.delete(company);
    }
    
    // ADMIN: Retrieves all registered companies.
    @Transactional(readOnly = true)
    public List<CompanyResponse> getAllCompaniesForAdmin() {

        return companyRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ADMIN: Retrieves any company by ID without checking recruiter ownership.
    @Transactional(readOnly = true)
    public CompanyResponse getCompanyByIdForAdmin(Long companyId) {

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Company not found"));

        return mapToResponse(company);
    }

    // ADMIN: Searches companies by name without case sensitivity.
    @Transactional(readOnly = true)
    public List<CompanyResponse> searchCompaniesForAdmin(String name) {

        return companyRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ADMIN: Retrieves all companies registered by a particular recruiter.
    @Transactional(readOnly = true)
    public List<CompanyResponse> getCompaniesByRecruiterForAdmin(
            Long recruiterId) {

        return companyRepository.findByRecruiterId(recruiterId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
}
