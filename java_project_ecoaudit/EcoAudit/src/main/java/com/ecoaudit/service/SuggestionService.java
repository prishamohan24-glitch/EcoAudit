package com.ecoaudit.service;

import com.ecoaudit.model.EmissionCategory;
import com.ecoaudit.model.Suggestion;
import com.ecoaudit.model.User;
import com.ecoaudit.repository.OperationalDataRepository;
import com.ecoaudit.repository.SuggestionRepository;
import com.ecoaudit.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SuggestionService {

    private final SuggestionRepository suggestionRepository;
    private final OperationalDataRepository dataRepository;
    private final UserRepository userRepository;

    public SuggestionService(SuggestionRepository suggestionRepository,
                             OperationalDataRepository dataRepository,
                             UserRepository userRepository) {
        this.suggestionRepository = suggestionRepository;
        this.dataRepository = dataRepository;
        this.userRepository = userRepository;
    }

    /**
     * Gets the currently authenticated User entity from the database.
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentEmail = authentication.getName();
        return userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + currentEmail));
    }

    /**
     * Calculates totals for the current user and returns a list of triggered suggestions.
     */
    public List<Suggestion> getTriggeredSuggestions() {
        User currentUser = getCurrentUser();
        List<Suggestion> triggeredSuggestions = new ArrayList<>();

        // Loop over every possible emission category
        for (EmissionCategory category : EmissionCategory.values()) {
            // 1. Get the user's total for that category
            Double total = dataRepository.sumTotalCarbonFootprintByUserAndCategory(currentUser, category);
            if (total == null) {
                total = 0.0;
            }

            // 2. Find all suggestions that exist for that category
            List<Suggestion> potentialSuggestions = suggestionRepository.findByCategory(category);

            // 3. Check if the user's total exceeds the threshold for any suggestion
            for (Suggestion suggestion : potentialSuggestions) {
                if (total > suggestion.getMinThreshold()) {
                    triggeredSuggestions.add(suggestion);
                }
            }
        }
        return triggeredSuggestions;
    }
}