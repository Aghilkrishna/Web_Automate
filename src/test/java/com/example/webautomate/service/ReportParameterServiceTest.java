package com.example.webautomate.service;

import com.example.webautomate.config.TestSuiteProperties;
import com.example.webautomate.model.ReportParameterCombination;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReportParameterServiceTest {

    private ReportParameterService buildService(String vendors, String levels, String types,
                                                String markets, String regions, String dates) {
        TestSuiteProperties props = new TestSuiteProperties();
        props.setBaseUrl("https://example.com");
        props.setPostLoginUrl("https://example.com/home");
        props.getCredentials().setUsername("u");
        props.getCredentials().setPassword("p");
        props.getLocators().setUsernameField("#u");
        props.getLocators().setPasswordField("#p");
        props.getLocators().setLoginButton("#l");
        props.getLocators().setLogoutButton("#o");

        TestSuiteProperties.ReportParams params = new TestSuiteProperties.ReportParams();
        params.setVendors(vendors);
        params.setReportLevels(levels);
        params.setReportTypes(types);
        params.setMarkets(markets);
        params.setRegions(regions);
        params.setDates(dates);
        props.getReport().setParams(params);
        return new ReportParameterService(props);
    }

    @Test
    void returnsEmptyListWhenNoParamsConfigured() {
        ReportParameterService service = buildService("", "", "", "", "", "");
        assertThat(service.generateCombinations()).isEmpty();
    }

    @Test
    void generatesTwoVendorCombinationsWithSingleOtherDimensions() {
        ReportParameterService service = buildService(
                "VendorA,VendorB", "Summary", "Monthly", "US", "East", "2024-01-01");
        List<ReportParameterCombination> combos = service.generateCombinations();
        assertThat(combos).hasSize(2);
        assertThat(combos.get(0).vendor()).isEqualTo("VendorA");
        assertThat(combos.get(1).vendor()).isEqualTo("VendorB");
    }

    @Test
    void generatesFullCartesianProductOfAllDimensions() {
        // 2 vendors × 2 levels × 2 types × 1 market × 1 region × 2 dates = 16
        ReportParameterService service = buildService(
                "V1,V2", "Summary,Detailed", "Monthly,Quarterly", "US", "East", "2024-01,2024-02");
        List<ReportParameterCombination> combos = service.generateCombinations();
        assertThat(combos).hasSize(2 * 2 * 2 * 1 * 1 * 2);
    }

    @Test
    void getLabelContainsAllDimensions() {
        ReportParameterService service = buildService(
                "VendorX", "Summary", "Monthly", "US", "East", "2024-01-01");
        ReportParameterCombination combo = service.generateCombinations().get(0);
        String label = combo.getLabel();
        assertThat(label).contains("VendorX", "Summary", "Monthly", "US", "East", "2024-01-01");
    }
}

