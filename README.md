# Web Automate (Spring Boot + Selenium)
This project is a Java 21 Spring Boot application that runs a configurable Selenium test suite and publishes execution reports as:
- HTML page (`/reports/latest`)
- Excel download (`/reports/latest.xlsx`)
## What is included
- Maven + Spring Boot project for JDK 21
- Selenium with ChromeDriver (via WebDriverManager)
- Dedicated `testsuite.properties` for all suite configuration
- Extensible automation task pipeline with ordered tasks:
  1. Open browser and navigate to base URL
  2. Login
  3. Navigate to post-login URL
  4. Logout
  5. Close browser
- In-memory run history and per-task metrics
- REST endpoint to trigger suite execution (`POST /suite/run`)
## Project structure
- `src/main/java/com/example/webautomate/config` - suite config binding
- `src/main/java/com/example/webautomate/tasks` - individual automation tasks
- `src/main/java/com/example/webautomate/service` - orchestration and history
- `src/main/java/com/example/webautomate/report` - Excel generation
- `src/main/java/com/example/webautomate/controller` - report and run endpoints
- `src/main/resources/testsuite.properties` - all runtime task configuration
## Quick start
1. Update selectors, URLs, and credentials in `src/main/resources/testsuite.properties`.
2. Run the application:
```bash
mvn spring-boot:run
```
3. Trigger suite run:
```bash
curl -X POST http://localhost:8080/suite/run
```
4. Open report page:
- `http://localhost:8080/reports/latest`
## Extending with new tasks
1. Create a new class implementing `AutomationTask`.
2. Add `@Component` and `@Order(n)`.
3. Use `AutomationContext` to access configuration and WebDriver.
The task is automatically included in the pipeline by Spring component scanning.
