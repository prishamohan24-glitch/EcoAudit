package com.ecoaudit;

import com.ecoaudit.model.Suggestion;
import com.ecoaudit.model.EmissionCategory;
import com.ecoaudit.repository.SuggestionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class EcoAuditApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcoAuditApplication.class, args);
	}

	// --- MODIFY THIS BEAN ---
	@Bean
	public CommandLineRunner demo(SuggestionRepository suggestionRepository) {
		return (args) -> {
			// Check if suggestions are already loaded
			if (suggestionRepository.count() == 0) {
				System.out.println("Loading sample suggestions...");
				suggestionRepository.save(new Suggestion(
						EmissionCategory.ELECTRICITY,
						150.0,
						"Your electricity usage is high. Consider switching to LED lighting and energy-efficient appliances.",
						"SDG 7, SDG 13",
						"https://sdgs.un.org/goals/goal7"
				));
				suggestionRepository.save(new Suggestion(
						EmissionCategory.COMPANY_VEHICLES,
						300.0,
						"Your fleet emissions are notable. Explore EV options or optimize delivery routes.",
						"SDG 11, SDG 13",
						"https://sdgs.un.org/goals/goal11"
				));
				suggestionRepository.save(new Suggestion(
						EmissionCategory.WASTE,
						100.0,
						"Consider implementing a comprehensive recycling program to reduce landfill waste.",
						"SDG 12",
						"https://sdgs.un.org/goals/goal12"
				));
				System.out.println("Sample suggestions loaded.");
			}
		};
	}
}