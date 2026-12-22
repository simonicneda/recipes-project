package com.recipes.backend.service;

import com.recipes.backend.domain.*;
import com.recipes.backend.dto.CreateReportDTO;
import com.recipes.backend.dto.RejectReportDTO;
import com.recipes.backend.dto.ReportDTO;
import com.recipes.backend.event.ReportCreatedEvent;
import com.recipes.backend.repository.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReportService {
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;
    private final RecipePhotoRepository recipePhotoRepository;
    private final CommentRepository commentRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final RecipeRatingRepository recipeRatingRepository;

    public ReportService(ReportRepository reportRepository, UserRepository userRepository, RecipeRepository recipeRepository, RecipePhotoRepository recipePhotoRepository, CommentRepository commentRepository, ApplicationEventPublisher eventPublisher, RecipeRatingRepository recipeRatingRepository){
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.recipeRepository = recipeRepository;
        this.recipePhotoRepository = recipePhotoRepository;
        this.commentRepository=commentRepository;
        this.eventPublisher = eventPublisher;
        this.recipeRatingRepository = recipeRatingRepository;
    }

    public Report createReport(CreateReportDTO dto){
        if(dto.getReason()==null || dto.getReason().trim().isEmpty()){
            throw new IllegalArgumentException("Razlog prijave je obavezan");
        }
        if (dto.getReporterId() == null) {
            throw new IllegalArgumentException("Korisnik je obavezan.");
        }

        if (dto.getContentId() == null || dto.getContentType() == null) {
            throw new IllegalArgumentException("Prijavljeni sadrzaj je obavezan.");
        }

        User reporter= userRepository.findById(dto.getReporterId()).orElseThrow(()->new RuntimeException("Ne postoji taj korisnik."));
        validateContent(dto);

        Report report=new Report();
        report.setReason(dto.getReason().trim());
        report.setReporter(reporter);
        report.setContentType(dto.getContentType());
        report.setContentId(dto.getContentId());
        report.setPhotoType(dto.getPhotoType());

        Report saved= reportRepository.save(report);
        eventPublisher.publishEvent(new ReportCreatedEvent(saved.getId()));
        return saved;
    }

    private void validateContent(CreateReportDTO dto){
        switch (dto.getContentType()){
            case RECIPE:
                if(!recipeRepository.existsById(dto.getContentId())){
                    throw new RuntimeException("Recept ne postoji.");
                }
                if (dto.getPhotoType() != null) {
                    throw new IllegalArgumentException("Tip fotografije se ne salje.");
                }
                break;
            case PHOTO:
                if (dto.getPhotoType() == null) {
                    throw new IllegalArgumentException("Morate navesti tip fotografije.");
                }

                if (dto.getPhotoType() == PhotoType.MAIN) {
                    Recipe recipe = recipeRepository.findById(dto.getContentId()).orElseThrow(() -> new RuntimeException("Recept ne postoji."));

                    if (recipe.getMainPhoto() == null || recipe.getMainPhoto().isBlank()) {
                        throw new RuntimeException("Glavna fotografija ne postoji.");

                }}else if (dto.getPhotoType() == PhotoType.ADDITIONAL) {
                    if (!recipePhotoRepository.existsById(dto.getContentId())) {
                        throw new RuntimeException("Dodatna fotografija ne postoji.");
                    }
                }
                break;
            case COMMENT:
                if (!commentRepository.existsById(dto.getContentId())) {
                    throw new RuntimeException("Komentar ne postoji.");
                }
                break;
        }
    }

    public List<ReportDTO> getMyReports(Long reporterId){
        if (!userRepository.existsById(reporterId)) {
            throw new RuntimeException("Korisnik ne postoji.");
        }

        return reportRepository.findAllByReporter_IdOrderByCreatedAtDesc(reporterId).stream()
                .map(ReportDTO::new).toList();
    }

    //izvrsava se unutar transakcije pa ne moramo save, automatski se radi update
    @Transactional
    public void withdrawReport(Long id,Long reporterId){
        Report report=reportRepository.findByIdAndReporter_Id(id,reporterId).orElseThrow(()->new RuntimeException("Ne postoji ta prijava."));
        report.withdraw();
    }

    public List<ReportDTO> getAllReports() {
        return reportRepository.findAllByStatusNotOrderByCreatedAtDesc(ReportStatus.WITHDRAWN)
                .stream().map(ReportDTO::new).toList();
    }
    public ReportDTO getReportDetails(Long reportId) {
        Report report = reportRepository.findByIdAndStatusNot(reportId, ReportStatus.WITHDRAWN)
                .orElseThrow(() -> new RuntimeException("Prijava ne postoji."));
        return new ReportDTO(report);
    }

    @Transactional
    public void rejectReport(Long reportId, RejectReportDTO dto){
        Report report=reportRepository.findById(reportId).orElseThrow(()->new RuntimeException("Prijava ne postoji."));

        if(report.getStatus()!=ReportStatus.NEW){
            throw new IllegalStateException("Prijava je vec obradjena.");
        }
        if(dto.getRejectionReason()==null||dto.getRejectionReason().trim().isEmpty()){
            throw new IllegalArgumentException("Razlog odbijanja je obavezan.");
        }

        report.setRejectionReason(dto.getRejectionReason().trim());
        report.setStatus(ReportStatus.REJECTED);
    }

    private void removeReportedContent(Report report){
        switch (report.getContentType()){
            case RECIPE :
                Long recipeId=report.getContentId();
                commentRepository.deleteByRecipeId(recipeId);
                recipeRatingRepository.deleteByRecipeId(recipeId);
                recipeRepository.removeOriginalLink(recipeId);
                recipeRepository.deleteById(recipeId);
                break;
            case PHOTO:
                if (report.getPhotoType()==PhotoType.MAIN) {
                    Recipe recipe = recipeRepository.findById(report.getContentId())
                            .orElseThrow(() -> new RuntimeException("Recept ne postoji."));
                    recipe.setMainPhoto(null);
                }else if (report.getPhotoType()==PhotoType.ADDITIONAL) {
                    recipePhotoRepository.deleteById(report.getContentId());
                }
                break;
            case COMMENT:
                commentRepository.deleteById(report.getContentId());
                break;
        }
    }

    @Transactional
    public void acceptReport(Long reportId) {
        Report report=reportRepository.findById(reportId).orElseThrow(()->new RuntimeException("Prijava ne postoji"));
        if(report.getStatus()!=ReportStatus.NEW){
            throw new IllegalStateException("Prijava je vec obradjena.");

        }

        removeReportedContent(report);
        report.setStatus(ReportStatus.ACCEPTED);
    }
}
