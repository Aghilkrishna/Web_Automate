package com.example.webautomate.config;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.TestPropertySource;
import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest(classes = TestSuitePropertiesBindingTest.TestConfig.class)
@TestPropertySource(properties = {
        "testsuite.base-url=https://foo.local",
        "testsuite.post-login-url=https://foo.local/home",
        "testsuite.credentials.username=user1",
        "testsuite.credentials.password=pass1",
        "testsuite.locators.username-field=#u",
        "testsuite.locators.password-field=#p",
        "testsuite.locators.login-button=#login",
        "testsuite.locators.logout-button=#logout"
})
class TestSuitePropertiesBindingTest {
    @Autowired
    private TestSuiteProperties properties;
    @Test
    void bindsAllConfigurationFields() {
        assertThat(properties.getBaseUrl()).isEqualTo("https://foo.local");
        assertThat(properties.getPostLoginUrl()).isEqualTo("https://foo.local/home");
        assertThat(properties.getCredentials().getUsername()).isEqualTo("user1");
        assertThat(properties.getLocators().getLogoutButton()).isEqualTo("#logout");
    }
    @Configuration
    @EnableAutoConfiguration
    @EnableConfigurationProperties(TestSuiteProperties.class)
    static class TestConfig {
    }
}
