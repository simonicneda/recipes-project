package com.recipes.backend.service;

import com.recipes.backend.domain.PhotoType;
import com.recipes.backend.domain.Recipe;
import com.recipes.backend.domain.Report;
import com.recipes.backend.domain.User;
import com.recipes.backend.dto.CreateReportDTO;
import com.recipes.backend.dto.ReportDTO;
import com.recipes.backend.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportService {
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;
    private final RecipePhotoRepository recipePhotoRepository;
    private final CommentRepository commentRepository;

    public ReportService(ReportRepository reportRepository,UserRepository userRepository,RecipeRepository recipeRepository,RecipePhotoRepository recipePhotoRepository,CommentRepository commentRepository){
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.recipeRepository = recipeRepository;
        this.recipePhotoRepository = recipePhotoRepository;
        this.commentRepository=commentRepository;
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

        return reportRepository.save(report);
    }

    private void validateContent(CreateReportDTO dto){
        switch (dto.getContentType()){
            case RECIPE:
                if(!reportRepository.existsById(dto.getContentId())){
                    throw new RuntimeException("recept ne postoji.");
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
                    }else if (dto.getPhotoType() == PhotoType.ADDITIONAL) {
                        if (!recipePhotoRepository.existsById(dto.getContentId())) {
                            throw new RuntimeException("Dodatna fotografija ne postoji.");
                        }
                    }

                    break;
                }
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
}
