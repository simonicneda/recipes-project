package com.recipes.backend.repository;

import com.recipes.backend.domain.CategoryProposal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryProposalRepository
        extends JpaRepository<CategoryProposal, Long> {

    List<CategoryProposal>
    findByAuthorUsernameOrderByCreatedAtDescIdDesc(
            String username);

    List<CategoryProposal> findAllByOrderByCreatedAtDescIdDesc();
}
