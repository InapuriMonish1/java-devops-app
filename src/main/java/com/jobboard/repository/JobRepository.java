package com.jobboard.repository;

import com.jobboard.entity.Job;
import com.jobboard.entity.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface JobRepository extends JpaRepository<Job, Long> {

    @Query("""
            SELECT j FROM Job j
            WHERE (:title IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :title, '%')))
              AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
              AND (:status IS NULL OR j.status = :status)
              AND (:minSalary IS NULL OR j.maxSalary IS NULL OR j.maxSalary >= :minSalary)
              AND (:maxSalary IS NULL OR j.minSalary IS NULL OR j.minSalary <= :maxSalary)
            """)
    Page<Job> search(
            @Param("title") String title,
            @Param("location") String location,
            @Param("status") JobStatus status,
            @Param("minSalary") BigDecimal minSalary,
            @Param("maxSalary") BigDecimal maxSalary,
            Pageable pageable
    );
}
