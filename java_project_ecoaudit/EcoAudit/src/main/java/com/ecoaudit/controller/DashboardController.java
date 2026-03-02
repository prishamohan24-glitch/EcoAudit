package com.ecoaudit.controller;

import com.ecoaudit.model.EmissionCategory;
import com.ecoaudit.model.OperationalData;
import com.ecoaudit.service.OperationalDataService;
import com.ecoaudit.service.SuggestionService;
import com.opencsv.CSVWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@Controller
public class DashboardController {

    private final OperationalDataService dataService;
    private final SuggestionService suggestionService;

    // --- MODIFIED CONSTRUCTOR ---
    public DashboardController(OperationalDataService dataService, SuggestionService suggestionService) {
        this.dataService = dataService;
        this.suggestionService = suggestionService;
    }

    @GetMapping("/")
    public String getDashboard(Model model) {
        model.addAttribute("allEntries", dataService.getAllDataEntries());
        model.addAttribute("totalFootprint", dataService.getTotalCarbonFootprint());
        model.addAttribute("newEntry", new OperationalData());
        model.addAttribute("categories", EmissionCategory.values());
        model.addAttribute("suggestions", suggestionService.getTriggeredSuggestions());

        return "index";
    }

    // --- THIS IS THE MISSING METHOD ---
    /**
     * Handles the form submission for adding a new entry.
     */
    @PostMapping("/add")
    public String addDataEntry(@ModelAttribute OperationalData newEntry) {
        dataService.saveDataEntry(newEntry);
        return "redirect:/";
    }

    // --- THIS IS THE OTHER MISSING METHOD ---
    /**
     * Handles the request to delete an entry.
     */
    @PostMapping("/delete")
    public String deleteDataEntry(@RequestParam Long id) {
        dataService.deleteDataEntry(id);
        return "redirect:/";
    }

    // --- ADD THIS NEW METHOD FOR CSV EXPORT ---
    @GetMapping("/export/csv")
    public void exportCsv(HttpServletResponse response) throws IOException {
        // Set file name and content type
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"eco-audit-report.csv\"");

        // Get data for the current user
        List<OperationalData> entries = dataService.getAllDataEntries();

        // Use try-with-resources to auto-close the writers
        try (PrintWriter writer = response.getWriter();
             CSVWriter csvWriter = new CSVWriter(writer,
                     CSVWriter.DEFAULT_SEPARATOR,
                     CSVWriter.NO_QUOTE_CHARACTER,
                     CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                     CSVWriter.DEFAULT_LINE_END)) {

            // Write header row
            String[] header = {"ID", "Date", "Category", "Description", "Amount", "Unit", "Footprint_kg_CO2e"};
            csvWriter.writeNext(header);

            // Write data rows
            for (OperationalData entry : entries) {
                String[] data = {
                        String.valueOf(entry.getId()),
                        entry.getEntryDate().toString(),
                        entry.getCategory().getDisplayName(),
                        entry.getDescription(),
                        String.valueOf(entry.getAmount()),
                        entry.getUnit(),
                        String.valueOf(entry.getCarbonFootprintKgeq())
                };
                csvWriter.writeNext(data);
            }
        }
    }
}