# Joining Guard
A prototype that helps recruiters spot joining concerns between offer acceptance and joining.

## Features
- Check-in scheduling for candidates who give consent (mock messages)
- Rule-based reply assessment, with Gemini analysis and fallback
- Alerts with reasons on a recruiter dashboard
- APIs for placement status and consent withdrawal

## Tech
Java 17, Spring Boot, PostgreSQL, Gemini API, HTML, CSS, JavaScript

## Run
1. Create a PostgreSQL database named `joiningguard`.
2. Create `src/main/resources/application-local.properties`:
   spring.datasource.password=YOUR_PASSWORD
   gemini.api-key=YOUR_KEY   (optional)
3. Run `.\mvnw spring-boot:run` and open http://localhost:8080

## Limitations
No login, real messaging or measured accuracy. Use demo data only; replies go to Google when Gemini is enabled.