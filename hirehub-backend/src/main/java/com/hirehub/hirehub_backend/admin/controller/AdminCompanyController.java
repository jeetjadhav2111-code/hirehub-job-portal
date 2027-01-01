package com.hirehub.hirehub_backend.admin.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hirehub.hirehub_backend.company.dto.CompanyResponse;
import com.hirehub.hirehub_backend.company.service.CompanyService;

@RestController
@RequestMapping("/api/v1/admin/companies")

// Only ADMIN users can access company management APIs.
@PreAuthorize("hasRole('ADMIN')")
public class AdminCompanyController {

    private final CompanyService companyService;

    // Constructor injection provides CompanyService.
    public AdminCompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    // ADMIN: View all registered companies.
    @GetMapping
    public List<CompanyResponse> getAllCompanies() {
        return companyService.getAllCompaniesForAdmin();
    }

    // ADMIN: View company details by ID.
    @GetMapping("/{id}")
    public CompanyResponse getCompanyById(@PathVariable Long id) {
        return companyService.getCompanyByIdForAdmin(id);
    }

    // ADMIN: Search companies by name.
    @GetMapping("/search")
    public List<CompanyResponse> searchCompanies(
            @RequestParam String name) {

        return companyService.searchCompaniesForAdmin(name);
    }

    // ADMIN: View companies belonging to a particular recruiter.
    @GetMapping("/recruiter/{recruiterId}")
    public List<CompanyResponse> getCompaniesByRecruiter(
            @PathVariable Long recruiterId) {

        return companyService.getCompaniesByRecruiterForAdmin(recruiterId);
    }
}