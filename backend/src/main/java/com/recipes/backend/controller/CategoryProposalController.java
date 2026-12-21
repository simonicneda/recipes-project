package com.recipes.backend.controller;

import com.recipes.backend.dto.CategoryDecisionDTO;
import com.recipes.backend.dto.CategoryProposalDTO;
import com.recipes.backend.dto.CreateCategoryProposalDTO;
import com.recipes.backend.service.CategoryProposalService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/category-proposals")
public class CategoryProposalController {

    private final CategoryProposalService proposalService;

    public CategoryProposalController(
            CategoryProposalService proposalService) {

        this.proposalService = proposalService;
    }

    @PostMapping
    public ResponseEntity<CategoryProposalDTO> createProposal(
            @Valid @RequestBody CreateCategoryProposalDTO dto,
            Principal principal) {

        CategoryProposalDTO result =
                proposalService.createProposal(
                        dto,
                        principal.getName()
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(result);
    }

    @GetMapping("/mine")
    public ResponseEntity<List<CategoryProposalDTO>>
    getMyProposals(Principal principal) {

        return ResponseEntity.ok(
                proposalService.getMyProposals(
                        principal.getName())
        );
    }

    @GetMapping
    public ResponseEntity<List<CategoryProposalDTO>>
    getAllProposals() {

        return ResponseEntity.ok(
                proposalService.getAllProposals());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CategoryProposalDTO> processProposal(
            @PathVariable("id") Long id,
            @Valid @RequestBody CategoryDecisionDTO dto) {

        CategoryProposalDTO result =
                proposalService.processProposal(id, dto);

        return ResponseEntity.ok(result);
    }
}
