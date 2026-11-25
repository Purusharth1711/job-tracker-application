package com.purusharth.jobtracker.repository;

import com.purusharth.jobtracker.entity.ApplicationStatus;
import com.purusharth.jobtracker.entity.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByUserId(Long userId);

    Optional<JobApplication> findByIdAndUserId(Long id, Long userId);

    @Query("""
            SELECT a FROM JobApplication a
            WHERE a.user.id = :userId
              AND (:status IS NULL OR a.status = :status)
              AND (:search IS NULL
                   OR LOWER(a.company) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(a.role) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<JobApplication> search(@Param("userId") Long userId,
                                @Param("status") ApplicationStatus status,
                                @Param("search") String search,
                                Pageable pageable);

    @Query("SELECT a.status, COUNT(a) FROM JobApplication a WHERE a.user.id = :userId GROUP BY a.status")
    List<Object[]> countByStatus(@Param("userId") Long userId);

    long countByUserIdAndAppliedDateGreaterThanEqual(Long userId, LocalDate date);
}