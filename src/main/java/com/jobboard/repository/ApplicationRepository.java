package com.jobboard.repository;

import com.jobboard.entity.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByJob_IdAndApplicant_Id(Long jobId, Long applicantId);
    Optional<Application> findByJob_IdAndApplicant_Id(Long jobId, Long applicantId);
    Page<Application> findByJob_Id(Long jobId, Pageable pageable);
    List<Application> findByApplicant_Id(Long applicantId);
}
