package com.example.webautomate.config;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
@Validated
@ConfigurationProperties(prefix = "testsuite")
public class TestSuiteProperties {
    @NotBlank
    private String baseUrl;
    @NotBlank
    private String postLoginUrl;
    @Valid
    private Credentials credentials = new Credentials();
    @Valid
    private Locators locators = new Locators();
    @Valid
    private Browser browser = new Browser();
    @Valid
    private Execution execution = new Execution();
    @Valid
    private Report report = new Report();

    public String getBaseUrl() {
        return baseUrl;
    }
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
    public String getPostLoginUrl() {
        return postLoginUrl;
    }
    public void setPostLoginUrl(String postLoginUrl) {
        this.postLoginUrl = postLoginUrl;
    }
    public Credentials getCredentials() {
        return credentials;
    }
    public void setCredentials(Credentials credentials) {
        this.credentials = credentials;
    }
    public Locators getLocators() {
        return locators;
    }
    public void setLocators(Locators locators) {
        this.locators = locators;
    }
    public Browser getBrowser() {
        return browser;
    }
    public void setBrowser(Browser browser) {
        this.browser = browser;
    }
    public Execution getExecution() {
        return execution;
    }
    public void setExecution(Execution execution) {
        this.execution = execution;
    }
    public Report getReport() {
        return report;
    }
    public void setReport(Report report) {
        this.report = report;
    }
    public static class Credentials {
        @NotBlank
        private String username;
        @NotBlank
        private String password;
        public String getUsername() {
            return username;
        }
        public void setUsername(String username) {
            this.username = username;
        }
        public String getPassword() {
            return password;
        }
        public void setPassword(String password) {
            this.password = password;
        }
    }
    public static class Locators {
        @NotBlank
        private String usernameField;
        @NotBlank
        private String passwordField;
        @NotBlank
        private String loginButton;
        @NotBlank
        private String logoutButton;
        public String getUsernameField() {
            return usernameField;
        }
        public void setUsernameField(String usernameField) {
            this.usernameField = usernameField;
        }
        public String getPasswordField() {
            return passwordField;
        }
        public void setPasswordField(String passwordField) {
            this.passwordField = passwordField;
        }
        public String getLoginButton() {
            return loginButton;
        }
        public void setLoginButton(String loginButton) {
            this.loginButton = loginButton;
        }
        public String getLogoutButton() {
            return logoutButton;
        }
        public void setLogoutButton(String logoutButton) {
            this.logoutButton = logoutButton;
        }
    }
    public static class Browser {
        private boolean headless = true;
        private int windowWidth = 1920;
        private int windowHeight = 1080;
        public boolean isHeadless() {
            return headless;
        }
        public void setHeadless(boolean headless) {
            this.headless = headless;
        }
        public int getWindowWidth() {
            return windowWidth;
        }
        public void setWindowWidth(int windowWidth) {
            this.windowWidth = windowWidth;
        }
        public int getWindowHeight() {
            return windowHeight;
        }
        public void setWindowHeight(int windowHeight) {
            this.windowHeight = windowHeight;
        }
    }
    public static class Execution {
        private boolean enabled;
        private boolean failFast = true;
        private int elementWaitSeconds = 15;
        private int failureHoldSeconds = 5;

        public boolean isEnabled() {
            return enabled;
        }
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
        public boolean isFailFast() {
            return failFast;
        }
        public void setFailFast(boolean failFast) {
            this.failFast = failFast;
        }
        public int getElementWaitSeconds() {
            return elementWaitSeconds;
        }
        public void setElementWaitSeconds(int elementWaitSeconds) {
            this.elementWaitSeconds = elementWaitSeconds;
        }
        public int getFailureHoldSeconds() {
            return failureHoldSeconds;
        }
        public void setFailureHoldSeconds(int failureHoldSeconds) {
            this.failureHoldSeconds = failureHoldSeconds;
        }
    }

    // ── New: Report configuration ────────────────────────────────────────────
    public static class Report {
        /** URL of the report generation menu page. */
        private String menuUrl = "";
        /** Directory where Chrome will save downloaded CSV files. */
        private String downloadDir = System.getProperty("user.home") + "/Downloads";
        @Valid
        private ReportLocators locators = new ReportLocators();
        @Valid
        private ReportParams params = new ReportParams();

        public String getMenuUrl() { return menuUrl; }
        public void setMenuUrl(String menuUrl) { this.menuUrl = menuUrl; }
        public String getDownloadDir() { return downloadDir; }
        public void setDownloadDir(String downloadDir) { this.downloadDir = downloadDir; }
        public ReportLocators getLocators() { return locators; }
        public void setLocators(ReportLocators locators) { this.locators = locators; }
        public ReportParams getParams() { return params; }
        public void setParams(ReportParams params) { this.params = params; }
    }

    /** CSS selectors for each field on the report generation form. */
    public static class ReportLocators {
        private String vendorDropdown = "";
        private String reportLevelDropdown = "";
        private String reportTypeDropdown = "";
        private String marketDropdown = "";
        private String regionDropdown = "";
        private String dateField = "";
        private String generateButton = "";
        /** Optional: explicit "Download CSV" link shown after generation. */
        private String downloadLink = "";

        public String getVendorDropdown() { return vendorDropdown; }
        public void setVendorDropdown(String v) { this.vendorDropdown = v; }
        public String getReportLevelDropdown() { return reportLevelDropdown; }
        public void setReportLevelDropdown(String v) { this.reportLevelDropdown = v; }
        public String getReportTypeDropdown() { return reportTypeDropdown; }
        public void setReportTypeDropdown(String v) { this.reportTypeDropdown = v; }
        public String getMarketDropdown() { return marketDropdown; }
        public void setMarketDropdown(String v) { this.marketDropdown = v; }
        public String getRegionDropdown() { return regionDropdown; }
        public void setRegionDropdown(String v) { this.regionDropdown = v; }
        public String getDateField() { return dateField; }
        public void setDateField(String v) { this.dateField = v; }
        public String getGenerateButton() { return generateButton; }
        public void setGenerateButton(String v) { this.generateButton = v; }
        public String getDownloadLink() { return downloadLink; }
        public void setDownloadLink(String v) { this.downloadLink = v; }
    }

    /**
     * Comma-separated parameter lists for each report dimension.
     * The task will run for every permutation (cartesian product) of these lists.
     * Empty list means "do not interact with that field".
     */
    public static class ReportParams {
        private String vendors = "";
        private String reportLevels = "";
        private String reportTypes = "";
        private String markets = "";
        private String regions = "";
        private String dates = "";

        public String getVendors() { return vendors; }
        public void setVendors(String v) { this.vendors = v; }
        public String getReportLevels() { return reportLevels; }
        public void setReportLevels(String v) { this.reportLevels = v; }
        public String getReportTypes() { return reportTypes; }
        public void setReportTypes(String v) { this.reportTypes = v; }
        public String getMarkets() { return markets; }
        public void setMarkets(String v) { this.markets = v; }
        public String getRegions() { return regions; }
        public void setRegions(String v) { this.regions = v; }
        public String getDates() { return dates; }
        public void setDates(String v) { this.dates = v; }

        public List<String> getVendorList()      { return parseList(vendors); }
        public List<String> getReportLevelList() { return parseList(reportLevels); }
        public List<String> getReportTypeList()  { return parseList(reportTypes); }
        public List<String> getMarketList()      { return parseList(markets); }
        public List<String> getRegionList()      { return parseList(regions); }
        public List<String> getDateList()        { return parseList(dates); }

        private List<String> parseList(String csv) {
            if (csv == null || csv.isBlank()) return List.of();
            return Arrays.stream(csv.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }
    }
}
