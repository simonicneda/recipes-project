package com.recipes.backend.repository;

import com.recipes.backend.domain.Report;
import com.recipes.backend.domain.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findAllByReporter_IdOrderByCreatedAtDesc(Long reporterId);
    Optional<Report> findByIdAndReporter_Id(Long id, Long reporterId);
    //sve sem povucenih
    List<Report> findAllByStatusNotOrderByCreatedAtDesc(ReportStatus status);
    Optional<Report> findByIdAndStatusNot(Long id, ReportStatus status);
}