package com.ecoaudit.service;

import com.ecoaudit.model.OperationalData;
import com.ecoaudit.model.User;
import com.ecoaudit.repository.OperationalDataRepository;
import com.ecoaudit.repository.UserRepository; // This import is correct
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperationalDataService {

    private final OperationalDataRepository dataRepository;
    private final CarbonCalculationService calculationService;
    private final UserRepository userRepository;

    public OperationalDataService(OperationalDataRepository dataRepository,
                                  CarbonCalculationService calculationService,
                                  UserRepository userRepository) {
        this.dataRepository = dataRepository;
        this.calculationService = calculationService;
        this.userRepository = userRepository;
    }

    /**
     * Gets the currently authenticated User entity from the database.
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // This 'name' is the email, as we configured in UserDetailsServiceImpl
        String currentEmail = authentication.getName();

        // --- THIS IS THE FIX ---
        // We find the user by their email, not username
        return userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + currentEmail));
    }

    /**
     * Gets all data entries for the CURRENTLY LOGGED-IN user.
     */
    public List<OperationalData> getAllDataEntries() {
        User currentUser = getCurrentUser();
        return dataRepository.findByUser(currentUser);
    }

    /**
     * Calculates the carbon footprint and saves a new data entry
     * for the CURRENTLY LOGGED-IN user.
     * @param data The OperationalData object from the controller's form.
     */
    public void saveDataEntry(OperationalData data) {
        User currentUser = getCurrentUser();

        double footprint = calculationService.calculateCarbonFootprint(
                data.getCategory(),
                data.getAmount(),
                data.getUnit()
        );

        data.setCarbonFootprintKgeq(footprint);
        data.setUser(currentUser);
        dataRepository.save(data);
    }

    /**
     * Deletes a data entry by its ID,
     * but only if it belongs to the CURRENTLY LOGGED-IN user.
     */
    public void deleteDataEntry(Long id) {
        User currentUser = getCurrentUser();
        OperationalData dataToDelete = dataRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new SecurityException("Data not found or user not authorized to delete"));

        dataRepository.delete(dataToDelete);
    }

    /**
     * Calculates the sum of all stored carbon footprints
     * for the CURRENTLY LOGGED-IN user.
     */
    public double getTotalCarbonFootprint() {
        User currentUser = getCurrentUser();
        Double total = dataRepository.sumTotalCarbonFootprintByUser(currentUser);
        return (total != null) ? total : 0.0;
    }
}