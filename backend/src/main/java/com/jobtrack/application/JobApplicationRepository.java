package com.jobtrack.application;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByCompanyContainingIgnoreCaseOrRoleContainingIgnoreCaseOrderByAppliedDateDesc(String company, String role);
    List<JobApplication> findAllByOrderByAppliedDateDesc();
    List<JobApplication> findByStatusOrderByAppliedDateDesc(ApplicationStatus status);
    long countByStatus(ApplicationStatus status);
}
