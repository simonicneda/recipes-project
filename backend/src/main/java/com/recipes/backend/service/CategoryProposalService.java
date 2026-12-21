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
                            + "."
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
}