package com.ecoaudit.model;

// This Enum represents the different scopes/categories of emissions.
// Using an Enum makes the code cleaner and less error-prone than strings.
public enum EmissionCategory {
    ELECTRICITY("Electricity (Scope 2)"),
    NATURAL_GAS("Natural Gas (Scope 1)"),
    COMPANY_VEHICLES("Company Vehicles (Scope 1)"),
    BUSINESS_TRAVEL("Business Travel (Scope 3)"),
    WASTE("Waste Disposal (Scope 3)"),
    WATER_SUPPLY("Water Supply (Scope 3)");

    private final String displayName;

    EmissionCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
