package com.ecoaudit.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

/**
 * This is our main Entity.
 * It represents a single piece of operational data entered by the SME.
 * The @Data annotation from Lombok automatically adds getters, setters, toString, etc.
 */
@Entity
@Table(name = "operational_data")
@Data
public class OperationalData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String description; // e.g., "Main Office", "Delivery Van"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmissionCategory category;

    @Column(nullable = false)
    private double amount; // e.g., 1000

    @Column(nullable = false)
    private String unit; // e.g., "kWh", "litres", "kg"

    @Column(nullable = false)
    private LocalDate entryDate;

    // This is the calculated value we will store
    @Column(nullable = false)
    private double carbonFootprintKgeq; // "kg CO2 equivalent"

    // This creates the foreign key 'user_id' in the table
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
