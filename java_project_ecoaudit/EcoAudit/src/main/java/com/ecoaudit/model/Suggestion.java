package com.ecoaudit.model;

import com.ecoaudit.model.EmissionCategory;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "suggestions")
@Data
@NoArgsConstructor
public class Suggestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmissionCategory category;

    // The minimum kg CO2e in this category to trigger the suggestion
    @Column(nullable = false)
    private double minThreshold;

    @Column(nullable = false, length = 1024)
    private String suggestionText;

    // e.g., "SDG 7, SDG 13"
    @Column
    private String sdgInfo;

    // e.g., a URL
    @Column
    private String sdgLink;

    public Suggestion(EmissionCategory category, double minThreshold, String suggestionText, String sdgInfo, String sdgLink) {
        this.category = category;
        this.minThreshold = minThreshold;
        this.suggestionText = suggestionText;
        this.sdgInfo = sdgInfo;
        this.sdgLink = sdgLink;
    }
}