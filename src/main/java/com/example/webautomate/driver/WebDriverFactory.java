package com.example.webautomate.driver;
import com.example.webautomate.config.TestSuiteProperties;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.stereotype.Component;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
@Component
public class WebDriverFactory {
    public WebDriver createDriver(TestSuiteProperties properties) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=%dx%d".formatted(
                properties.getBrowser().getWindowWidth(),
                properties.getBrowser().getWindowHeight()
        ));
        options.addArguments("--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
        if (properties.getBrowser().isHeadless()) {
            options.addArguments("--headless=new");
        }

        // Configure automatic CSV download (no prompt, no viewer)
        String downloadDir = properties.getReport().getDownloadDir();
        new File(downloadDir).mkdirs();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir);
        prefs.put("download.prompt_for_download", false);
        prefs.put("download.directory_upgrade", true);
        prefs.put("safebrowsing.enabled", false);
        // Force CSV to download rather than open inline
        prefs.put("plugins.always_open_pdf_externally", true);
        options.setExperimentalOption("prefs", prefs);

        return new ChromeDriver(options);
    }
    public void closeDriver(WebDriver webDriver) {
        if (webDriver != null) {
            webDriver.quit();
        }
    }
}
