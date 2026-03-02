package com.ecoaudit.repository;

import com.ecoaudit.model.EmissionCategory;
import com.ecoaudit.model.OperationalData;
import com.ecoaudit.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
/**
 * Spring Data JPA Repository.
 * This interface gives us all standard CRUD (Create, Read, Update, Delete)
 * methods for the OperationalData entity for free.
 */
@Repository
public interface OperationalDataRepository extends JpaRepository<OperationalData, Long> {

    // --- MODIFIED METHODS ---
    // Finds all entries for a specific user
    List<OperationalData> findByUser(User user);

    // Finds a single entry by its ID *and* the user, to make sure
    // a user can't delete another user's data
    Optional<OperationalData> findByIdAndUser(Long id, User user);

    // MODIFIED: Calculates the sum only for a specific user
    @Query("SELECT SUM(d.carbonFootprintKgeq) FROM OperationalData d WHERE d.user = :user")
    Double sumTotalCarbonFootprintByUser(@Param("user") User user);

    @Query("SELECT SUM(d.carbonFootprintKgeq) FROM OperationalData d WHERE d.user = :user AND d.category = :category")
    Double sumTotalCarbonFootprintByUserAndCategory(@Param("user") User user, @Param("category") EmissionCategory category);
}