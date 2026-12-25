package com.placementportal.service;

import com.placementportal.dto.request.CompanyRequest;
import com.placementportal.dto.response.CompanyResponse;
import com.placementportal.entity.Company;
import com.placementportal.exception.DuplicateResourceException;
import com.placementportal.exception.ResourceNotFoundException;
import com.placementportal.repository.CompanyRepository;
import com.placementportal.repository.JobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;

    public CompanyService(CompanyRepository companyRepository, JobRepository jobRepository) {
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
    }

    @Transactional
    public CompanyResponse createCompany(CompanyRequest request) {
        String name = request.getName().trim();
        if (companyRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Company with name '" + name + "' already exists");
        }
        Company company = new Company();
        applyRequest(company, request);
        company.setName(name);
        return mapToResponse(companyRepository.save(company));
    }

    @Transactional(readOnly = true)
    public List<CompanyResponse> getAllCompanies(boolean activeOnly) {
        List<Company> list = activeOnly
                ? companyRepository.findByActiveTrueOrderByNameAsc()
                : companyRepository.findAllByOrderByNameAsc();
        return list.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public CompanyResponse getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + id));
        return mapToResponse(company);
    }

    @Transactional
    public CompanyResponse updateCompany(Long id, CompanyRequest request) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + id));
        String name = request.getName().trim();
        if (companyRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Another company with name '" + name + "' already exists");
        }
        applyRequest(company, request);
        company.setName(name);
        return mapToResponse(companyRepository.save(company));
    }

    @Transactional
    public CompanyResponse setCompanyStatus(Long id, boolean active) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + id));
        company.setActive(active);
        return mapToResponse(companyRepository.save(company));
    }

    @Transactional
    public void deleteCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + id));
        long jobCount = jobRepository.countByCompanyId(id);
        if (jobCount > 0) {
            throw new IllegalStateException(
                    "Cannot delete company with " + jobCount + " associated job(s). Deactivate it instead."
            );
        }
        companyRepository.delete(company);
    }

    private void applyRequest(Company c, CompanyRequest r) {
        c.setIndustry(trimToNull(r.getIndustry()));
        c.setLocation(trimToNull(r.getLocation()));
        c.setWebsite(trimToNull(r.getWebsite()));
        c.setDescription(trimToNull(r.getDescription()));
        c.setContactName(trimToNull(r.getContactName()));
        c.setContactEmail(trimToNull(r.getContactEmail()));
        c.setContactPhone(trimToNull(r.getContactPhone()));
        if (r.getActive() != null) c.setActive(r.getActive());
    }

    public CompanyResponse mapToResponse(Company c) {
        CompanyResponse r = new CompanyResponse();
        r.setId(c.getId());
        r.setName(c.getName());
        r.setIndustry(c.getIndustry());
        r.setLocation(c.getLocation());
        r.setWebsite(c.getWebsite());
        r.setDescription(c.getDescription());
        r.setContactName(c.getContactName());
        r.setContactEmail(c.getContactEmail());
        r.setContactPhone(c.getContactPhone());
        r.setActive(Boolean.TRUE.equals(c.getActive()));
        r.setJobCount(jobRepository.countByCompanyId(c.getId()));
        r.setCreatedAt(c.getCreatedAt());
        return r;
    }

    private String trimToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }
}
