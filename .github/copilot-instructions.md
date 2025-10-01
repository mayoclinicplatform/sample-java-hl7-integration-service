# AI Coding Assistant Instructions

## Project Overview
This is a Spring Boot 3.5.6 application designed for message processing using Google Cloud Pub/Sub and PostgreSQL. The architecture follows a simple three-layer pattern: model → repository → service.

## Key Architecture Patterns

### Package Structure Convention
- **Critical**: The package name uses underscores (`sample_solution_dev`) instead of hyphens due to Java naming constraints
- Original intended name was `sample-solution-dev` but converted to `sample_solution_dev` for Java compatibility
- All code follows the pattern: `com.samplesolutiondev.sample_solution_dev.*`

### Database & Entity Design
- Uses PostgreSQL with JPA/Hibernate
- **Entity Pattern**: `MessageMetadata` entity uses UUID primary keys with `@GeneratedValue(generator = "uuid2")`
- **Table Naming**: Entity name annotation `@Entity(name = "message_metadata")` maps to snake_case table names
- **Lombok Integration**: Uses `@Data` and `@AllArgsConstructor` extensively - always include these for new entities

### External Integrations
- **Google Cloud Pub/Sub**: Primary message queue (version 6.2.1)
- **PostgreSQL**: Database backend with connection to `hl7message` database
- **Configuration**: Database credentials in `application.properties` (localhost:5432, user: postgres, password: Admin)

## Development Workflow

### Build & Run
```bash
# Use Maven wrapper for consistency
./mvnw spring-boot:run
# Or standard Maven commands
mvn spring-boot:run
```

### Database Setup
- Requires PostgreSQL running on localhost:5432
- Database name: `hl7message`
- Note: `spring.jpa.hibernate.ddl-auto=update` is commented out - manage schema manually

### Testing
- Minimal test structure with `@SpringBootTest`
- Tests should use the same package structure as main code

## Code Conventions

### Entity Development
When creating new entities:
1. Use `@Data` from Lombok for getters/setters/toString
2. Use `@Entity(name = "table_name")` with snake_case table names
3. UUID primary keys with `@GeneratedValue(generator = "uuid2")`
4. Include `@AllArgsConstructor` if needed

### Repository Pattern
- Extend `JpaRepository<Entity, UUID>` for data access
- Use `@Repository` annotation
- Keep repositories simple - complex queries can be added as needed

### Service Layer
- `MessageProcessor` is the main service class (currently empty - implementation needed)
- Services should handle business logic and coordinate between repositories and external systems

## Dependencies & Versions
- **Java 21** (specified in pom.xml)
- **Spring Boot 3.5.6** (parent version)
- **Google Cloud Pub/Sub**: `spring-cloud-gcp-starter-pubsub:6.2.1`
- **PostgreSQL Driver**: `42.7.4`
- **Spring Data JPA**: `3.4.0`

## Development Notes
- Lombok annotation processing is configured in Maven compiler plugin
- Spring Security dependency present but no custom security configuration visible
- Actuator enabled for monitoring endpoints
- GCP Pub/Sub debug logging is enabled in application.properties