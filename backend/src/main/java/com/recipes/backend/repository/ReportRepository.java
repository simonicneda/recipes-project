package com.recipes.backend.repository;

import com.recipes.backend.domain.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findAllByReporter_IdOrderByCreatedAtDesc(Long reporterId);
}