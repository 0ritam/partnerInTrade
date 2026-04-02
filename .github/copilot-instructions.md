# Copilot Instructions for partner-in-trade-backend

## Project Overview
- **Type:** Spring Boot 3.5 (Java 21) backend for a Trading Journal Application
- **Structure:** Follows standard Spring Boot conventions with `controllers`, `entities`, `repository`, and `services` packages (currently empty, but intended for MVC separation)
- **Entry Point:** `src/main/java/com/partner_in_trade/trade/PartnerInTradeApplication.java`
- **Build Tool:** Maven (see `pom.xml`)
- **Database:** PostgreSQL (configured via environment variables in `application.properties`)

## Key Workflows
- **Build:** `./mvnw clean package` (uses Maven Wrapper)
- **Run:** `./mvnw spring-boot:run` (runs on port 8080 by default)
- **Test:** `./mvnw test` (JUnit 5, Spring Boot Test)
- **Dev Tools:** Spring Boot DevTools is included for hot reload

## Configuration
- **Environment Variables:**
  - `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` must be set for DB connectivity
- **JPA:**
  - `spring.jpa.hibernate.ddl-auto=update` (auto-migrates schema)
  - SQL logging enabled (`spring.jpa.show-sql=true`)
- **Actuator:** Health/info endpoints enabled for monitoring

## Patterns & Conventions
- **Package Naming:** Uses underscores (`com.partner_in_trade.trade`) due to Maven/Java restrictions
- **Lombok:** Used for reducing boilerplate in entities (see `pom.xml`)
- **Testing:** Only a context load test exists by default; add more in `src/test/java/com/partner_in_trade/trade/`
- **Static/Template Resources:** Place in `src/main/resources/static/` and `src/main/resources/templates/`

## Integration Points
- **Database:** PostgreSQL via Spring Data JPA
- **External Config:** All sensitive config via environment variables
- **Actuator:** Exposes `/actuator/health` and `/actuator/info` endpoints

## Examples
- **Add a REST Controller:** Place in `controllers/`, annotate with `@RestController`
- **Add a JPA Entity:** Place in `entities/`, annotate with `@Entity`, use Lombok for getters/setters
- **Add a Repository:** Place in `repository/`, extend `JpaRepository`
- **Add a Service:** Place in `services/`, annotate with `@Service`

## References
- See `HELP.md` for Maven inheritance notes and links to Spring/Maven docs
- See `application.properties` for runtime config
- See `pom.xml` for dependencies and plugins

---
If any conventions or workflows are unclear, please ask for clarification or check the referenced files.