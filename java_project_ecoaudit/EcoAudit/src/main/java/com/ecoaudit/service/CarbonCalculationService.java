package com.ecoaudit.service;

import com.ecoaudit.model.EmissionCategory;
import org.springframework.stereotype.Service;

/**
 * This service contains the "core logic" for the calculator.
 * It converts operational data (e.g., 1000 kWh) into kg CO2e.
 *
 * !! IMPORTANT !!
 * These emission factors are EXAMPLES. For a real application,
 * these factors must be sourced from official, up-to-date databases
 * (e.g., from the EPA, DEFRA, or other regional bodies) and should
 * be stored in their own database table, not hard-coded.
 */
@Service
public class CarbonCalculationService {

    public double calculateCarbonFootprint(EmissionCategory category, double amount, String unit) {
        double emissionFactor = getEmissionFactor(category, unit);
        return amount * emissionFactor;
    }

    private double getEmissionFactor(EmissionCategory category, String unit) {
        // This logic should be externalized to a database table in a real app.
        switch (category) {
            case ELECTRICITY:
                if ("kWh".equalsIgnoreCase(unit)) {
                    return 0.233; // Example: kg CO2e per kWh (grid-dependent)
                }
                break;
            case NATURAL_GAS:
                if ("kWh".equalsIgnoreCase(unit)) {
                    return 0.184; // Example: kg CO2e per kWh
                }
                if ("m3".equalsIgnoreCase(unit)) {
                    return 2.03; // Example: kg CO2e per m^3
                }
                break;
            case COMPANY_VEHICLES:
                if ("litres_petrol".equalsIgnoreCase(unit)) {
                    return 2.31; // Example: kg CO2e per litre of petrol
                }
                if ("litres_diesel".equalsIgnoreCase(unit)) {
                    return 2.68; // Example: kg CO2e per litre of diesel
                }
                break;
            case BUSINESS_TRAVEL:
                if ("km_flight".equalsIgnoreCase(unit)) {
                    return 0.145; // Example: kg CO2e per km (short-haul flight)
                }
                break;
            case WASTE:
                if ("kg".equalsIgnoreCase(unit)) {
                    return 0.45; // Example: kg CO2e per kg of mixed waste to landfill
                }
                break;
            case WATER_SUPPLY:
                if ("m3".equalsIgnoreCase(unit)) {
                    return 0.141; // Example: kg CO2e per m^3 of water supplied
                }
                break;
        }
        // If no factor is found, return 0 to avoid errors
        return 0.0;
    }
}
