package com.ecoaudit.repository;

import com.ecoaudit.model.EmissionCategory;
import com.ecoaudit.model.Suggestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SuggestionRepository extends JpaRepository<Suggestion, Long> {

    // Finds all potential suggestions for a given category
    List<Suggestion> findByCategory(EmissionCategory category);
}