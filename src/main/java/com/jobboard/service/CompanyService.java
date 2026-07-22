package com.jobboard.service;

import com.jobboard.dto.request.CompanyRequest;
import com.jobboard.dto.response.CompanyResponse;

import java.util.List;

public interface CompanyService {
    CompanyResponse create(CompanyRequest request);
    CompanyResponse getById(Long id);
    List<CompanyResponse> getAll();
    CompanyResponse update(Long id, CompanyRequest request);
    void delete(Long id);
}
