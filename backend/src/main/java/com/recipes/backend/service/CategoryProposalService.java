package com.recipes.backend.service;

import com.recipes.backend.domain.CategoryProposal;
import com.recipes.backend.domain.Role;
import com.recipes.backend.domain.User;
import com.recipes.backend.dto.CategoryProposalDTO;
import com.recipes.backend.dto.CreateCategoryProposalDTO;
import com.recipes.backend.repository.CategoryProposalRepository;
import com.recipes.backend.repository.IngredientCategoryRepository;
import com.recipes.backend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.recipes.backend.domain.CategoryProposalStatus;
import com.recipes.backend.domain.IngredientCategory;

import com.recipes.backend.dto.CategoryDecisionDTO;
import com.recipes.backend.domain.NotificationTargetType;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryProposalService {

    private final CategoryProposalRepository proposalRepository;

    private final IngredientCategoryRepository categoryRepository;

    private final UserRepository userRepository;

    private final NotificationService notificationService;

    public CategoryProposalService(
            CategoryProposalRepository proposalRepository,
            IngredientCategoryRepository categoryRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.proposalRepository = proposalRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public CategoryProposalDTO createProposal(
            CreateCategoryProposalDTO dto,
            String username) {

        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Korisnik nije pronađen."
                ));

        String proposedName = dto.getProposedName().trim();

        if (categoryRepository.existsByNameIgnoreCase(
                proposedName)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Kategorija već postoji."
            );
        }

        CategoryProposal proposal = new CategoryProposal(
                dto.getIngredientName().trim(),
                proposedName,
                dto.getExplanation(),
                author
        );

        CategoryProposal savedProposal =
                proposalRepository.save(proposal);

        List<User> admins =
                userRepository.findByRole(Role.ADMIN);

        for (User admin : admins) {

            notificationService.createNotification(
                    admin.getUsername(),
                    "Korisnik " + username
                            + " je predložio novu kategoriju "
                            + proposedName
                            + " za namirnicu "
                            + savedProposal.getIngredientName()
                            + ".",
                    NotificationTargetType.CATEGORY_PROPOSAL,
                    savedProposal.getId()
            );
        }

        return new CategoryProposalDTO(savedProposal);
    }

    @Transactional(readOnly = true)
    public List<CategoryProposalDTO> getMyProposals(
            String username) {

        List<CategoryProposal> proposals =
                proposalRepository
                        .findByAuthorUsernameOrderByCreatedAtDescIdDesc(
                                username);

        List<CategoryProposalDTO> result =
                new ArrayList<>();

        for (CategoryProposal proposal : proposals) {

            result.add(new CategoryProposalDTO(proposal));
        }

        return result;
    }

    @Transactional(readOnly = true)
    public List<CategoryProposalDTO> getAllProposals() {

        List<CategoryProposal> proposals =
                proposalRepository
                        .findAllByOrderByCreatedAtDescIdDesc();

        List<CategoryProposalDTO> result =
                new ArrayList<>();

        for (CategoryProposal proposal : proposals) {

            result.add(new CategoryProposalDTO(proposal));
        }

        return result;
    }

    @Transactional
    public CategoryProposalDTO processProposal(
            Long id,
            CategoryDecisionDTO dto) {

        CategoryProposal proposal =
                proposalRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Predlog nije pronađen."
                                ));

        if (proposal.getStatus()
                != CategoryProposalStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Predlog je već obrađen."
            );
        }

        String message;

        if (dto.getStatus()
                == CategoryProposalStatus.ACCEPTED) {

            if (categoryRepository.existsByNameIgnoreCase(
                    proposal.getProposedName())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Kategorija već postoji."
                );
            }

            IngredientCategory category =
                    new IngredientCategory(
                            proposal.getProposedName());

            categoryRepository.save(category);

            proposal.setStatus(
                    CategoryProposalStatus.ACCEPTED);

            message = "Vaš predlog kategorije "
                    + proposal.getProposedName()
                    + " je prihvaćen.";

        } else if (dto.getStatus()
                == CategoryProposalStatus.REJECTED) {

            proposal.setStatus(
                    CategoryProposalStatus.REJECTED);

            message = "Vaš predlog kategorije "
                    + proposal.getProposedName()
                    + " je odbijen.";

        } else if (dto.getStatus()
                == CategoryProposalStatus.ALTERNATIVE) {

            String alternative = dto.getAlternativeCategory();

            if (alternative == null || alternative.isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Unesite alternativnu kategoriju."
                );
            }

            alternative = alternative.trim();

            if (alternative.equalsIgnoreCase(
                    proposal.getProposedName())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Unesite drugačiju kategoriju."
                );
            }

            proposal.setStatus(
                    CategoryProposalStatus.ALTERNATIVE);

            proposal.setAlternativeCategory(alternative);

            message = "Za namirnicu "
                    + proposal.getIngredientName()
                    + " administrator predlaže kategoriju "
                    + alternative + ".";

        } else {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Neispravna odluka."
            );
        }

        proposalRepository.save(proposal);

        notificationService.createNotification(
                proposal.getAuthor().getUsername(),
                message,
                NotificationTargetType.CATEGORY_PROPOSAL,
                proposal.getId()
        );

        return new CategoryProposalDTO(proposal);
    }
}