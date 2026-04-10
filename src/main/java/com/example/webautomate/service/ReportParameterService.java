package com.example.webautomate.service;

import com.example.webautomate.config.TestSuiteProperties;
import com.example.webautomate.model.ReportParameterCombination;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the full cartesian product (permutation set) of all configured report
 * parameter lists.  Any list that is empty is treated as a single empty-string
 * entry so the overall combination list is still non-empty – the task will then
 * skip interaction with that particular form field.
 */
@Service
public class ReportParameterService {

    private final TestSuiteProperties properties;

    public ReportParameterService(TestSuiteProperties properties) {
        this.properties = properties;
    }

    /**
     * Returns every combination of [vendor × reportLevel × reportType × market × region × date].
     * Returns an empty list when ALL six parameter lists are empty (report generation disabled).
     */
    public List<ReportParameterCombination> generateCombinations() {
        var params = properties.getReport().getParams();

        List<String> vendors      = nonEmptyOrSingle(params.getVendorList());
        List<String> levels       = nonEmptyOrSingle(params.getReportLevelList());
        List<String> types        = nonEmptyOrSingle(params.getReportTypeList());
        List<String> markets      = nonEmptyOrSingle(params.getMarketList());
        List<String> regions      = nonEmptyOrSingle(params.getRegionList());
        List<String> dates        = nonEmptyOrSingle(params.getDateList());

        // If every list is "empty" (defaulted to single empty string) there is
        // nothing configured – return empty so the task can skip gracefully.
        boolean allEmpty = params.getVendorList().isEmpty()
                && params.getReportLevelList().isEmpty()
                && params.getReportTypeList().isEmpty()
                && params.getMarketList().isEmpty()
                && params.getRegionList().isEmpty()
                && params.getDateList().isEmpty();
        if (allEmpty) {
            return List.of();
        }

        List<ReportParameterCombination> combinations = new ArrayList<>();
        for (String vendor : vendors) {
            for (String level : levels) {
                for (String type : types) {
                    for (String market : markets) {
                        for (String region : regions) {
                            for (String date : dates) {
                                combinations.add(new ReportParameterCombination(
                                        vendor, level, type, market, region, date));
                            }
                        }
                    }
                }
            }
        }
        return combinations;
    }

    /** Returns the list as-is when non-empty, otherwise returns a single empty-string list. */
    private List<String> nonEmptyOrSingle(List<String> list) {
        return list.isEmpty() ? List.of("") : list;
    }
}

