package com.recipes.backend.controller;

import com.recipes.backend.domain.Report;
import com.recipes.backend.dto.CreateReportDTO;
import com.recipes.backend.dto.RejectReportDTO;
import com.recipes.backend.dto.ReportDTO;
import com.recipes.backend.service.ReportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "http://localhost:4200")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<String> createReport(@RequestBody CreateReportDTO dto) {
        try{
            Report report=reportService.createReport(dto);
            return new ResponseEntity<>(HttpStatus.CREATED);
        }catch (IllegalArgumentException e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping(value = "/my",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ReportDTO>> getMyReports(@RequestParam Long reporterId) {
        try{
            List<ReportDTO> reports=reportService.getMyReports(reporterId);
            return new ResponseEntity<>(reports,HttpStatus.OK);
        }catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PatchMapping("/{reportId}/withdraw")
    public ResponseEntity<String> withdrawReport(@PathVariable Long reportId,@RequestParam Long reporterId){
        try {
            reportService.withdrawReport(reportId, reporterId);
            return new ResponseEntity<>("Prijava je uspesno povucena.",HttpStatus.OK);

        } catch (IllegalStateException e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.CONFLICT);

        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/admin")
    public ResponseEntity<List<ReportDTO>> getAllReports() {
        List<ReportDTO> reports = reportService.getAllReports();
        return new ResponseEntity<>(reports, HttpStatus.OK);
    }

    @GetMapping("/admin/{reportId}")
    public ResponseEntity<?> getReportDetails(@PathVariable Long reportId) {
        try {
            ReportDTO report = reportService.getReportDetails(reportId);
            return new ResponseEntity<>(report, HttpStatus.OK);

        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @PatchMapping("/{reportId}/reject")
    public ResponseEntity<String> rejectReport(@PathVariable Long reportId, @RequestBody RejectReportDTO dto) {
        try {
            reportService.rejectReport(reportId, dto);
            return new ResponseEntity<String>("Prijava je odbijena.",HttpStatus.OK);

        } catch (IllegalArgumentException e) {
            return new ResponseEntity<String>(e.getMessage(),HttpStatus.BAD_REQUEST);

        } catch (IllegalStateException e) {
            return new ResponseEntity<String>(e.getMessage(),HttpStatus.CONFLICT);

        } catch (RuntimeException e) {
            return new ResponseEntity<String>(e.getMessage(),HttpStatus.NOT_FOUND);
        }
    }

    @PatchMapping("/{reportId}/accept")
    public ResponseEntity<String> acceptReport(@PathVariable Long reportId) {
        try {
            reportService.acceptReport(reportId);
            return new ResponseEntity<String>("Prijava je prihvacena.",HttpStatus.OK);

        } catch (IllegalStateException e) {
            return new ResponseEntity<String>(e.getMessage(),HttpStatus.CONFLICT);
        } catch (RuntimeException e) {
            return new ResponseEntity<String>(e.getMessage(),HttpStatus.NOT_FOUND);
        }
    }

}
