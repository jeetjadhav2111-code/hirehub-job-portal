
package com.hirehub.hirehub_backend.company.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.hirehub.hirehub_backend.company.dto.CompanyResponse;
import com.hirehub.hirehub_backend.company.dto.CreateCompanyRequest;
import com.hirehub.hirehub_backend.company.dto.UpdateCompanyRequest;
import com.hirehub.hirehub_backend.company.service.CompanyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/companies")
@PreAuthorize("hasRole('RECRUITER')")
public class CompanyController {

    private final CompanyService companyService;

    // Constructor injection provides the company service.
    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    // Registers a new company for the authenticated recruiter.
    @PostMapping
    public ResponseEntity<CompanyResponse> createCompany(
            @Valid @RequestBody CreateCompanyRequest request) {

        CompanyResponse response = companyService.createCompany(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Returns all companies owned by the logged-in recruiter.
    @GetMapping("/my")
    public ResponseEntity<List<CompanyResponse>> getMyCompanies() {

        return ResponseEntity.ok(companyService.getMyCompanies());
    }

    // Returns a specific company after ownership validation.
    @GetMapping("/{id}")
    public ResponseEntity<CompanyResponse> getCompanyById(
            @PathVariable Long id) {

        return ResponseEntity.ok(companyService.getCompanyById(id));
    }

    // Updates the details of a company owned by the recruiter.
    @PutMapping("/{id}")
    public ResponseEntity<CompanyResponse> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCompanyRequest request) {

        return ResponseEntity.ok(
                companyService.updateCompany(id, request));
    }

    // Deletes a company owned by the authenticated recruiter.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompany(@PathVariable Long id) {

        companyService.deleteCompany(id);

        return ResponseEntity.noContent().build();
    }
}
