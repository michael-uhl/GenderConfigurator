# Gender Transform Backend

Backend API for AI-powered German text gendering transformation.

## Technology Stack

- **Java 21** with modern language features (Records, Pattern Matching, Text Blocks)
- **Spring Boot 3.3.6**
- **Spring WebFlux** for reactive HTTP client (OpenRouter API)
- **Spring Data Redis** for caching
- **MapStruct 1.5.5** for object mapping
- **Lombok** for boilerplate reduction
- **Bean Validation** for request validation

## Project Structure

```
backend/
├── src/main/java/de/gendertransform/
│   ├── GenderTransformApplication.java       # Main application class
│   ├── api/                                   # REST API layer
│   │   ├── controller/                        # REST controllers
│   │   ├── dto/                               # Data Transfer Objects
│   │   ├── exception/                         # Exception handlers
│   │   └── mapper/                            # MapStruct mappers
│   ├── domain/                                # Business logic layer
│   │   ├── model/                             # Domain models (e.g., GenderMode enum)
│   │   └── service/                           # Business services
│   ├── integration/                           # External integrations
│   │   ├── openrouter/                        # OpenRouter API client
│   │   │   └── dto/                           # OpenRouter DTOs
│   │   └── prompt/                            # AI prompt builders
│   └── config/                                # Spring configuration
├── src/main/resources/
│   ├── application.yml                        # Main configuration
│   └── application-dev.yml                    # Development profile
└── src/test/java/de/gendertransform/         # Test classes
```

## Prerequisites

- **Java 21** or higher
- **Maven 3.6+**
- **Redis** (for caching)
- **OpenRouter API Key** (for AI transformations)

## Configuration

### Environment Variables

Set the following environment variables:

```bash
export OPENROUTER_API_KEY=sk-or-your-api-key
export OPENROUTER_MODEL=anthropic/claude-sonnet-4  # Optional, defaults to claude-sonnet-4
export REDIS_HOST=localhost                         # Optional, defaults to localhost
export REDIS_PORT=6379                              # Optional, defaults to 6379
```

### Application Profiles

- **default**: Production configuration (`application.yml`)
- **dev**: Development configuration with DEBUG logging (`application-dev.yml`)

## Building the Project

```bash
# Build without running tests
mvn clean install -DskipTests

# Build with tests
mvn clean install

# Run tests only
mvn test
```

## Running the Application

### Development Mode

```bash
# Run with dev profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Or with environment variables
OPENROUTER_API_KEY=your-key ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Production Mode

```bash
# Build JAR
mvn clean package

# Run JAR
java -jar target/gender-transform-backend-0.1.0-SNAPSHOT.jar
```

## API Endpoints

Once running, the API is available at `http://localhost:8080`

### Planned Endpoints

- `POST /api/v1/transform` - Transform text between gender modes
- `GET /api/v1/modes` - Get available gender modes
- `GET /actuator/health` - Health check endpoint
- `GET /actuator/info` - Application info
- `GET /actuator/metrics` - Application metrics

## Development Guidelines

### Code Style

- Use Java 21 features (Records, Pattern Matching, Text Blocks)
- Constructor injection via Lombok's `@RequiredArgsConstructor` with `final` fields
- Keep controllers thin - delegate to services
- Use DTOs to decouple API from domain models
- MapStruct for object mapping between layers
- Bean Validation for input validation

### Testing

- Unit tests for services (Mockito)
- Integration tests for controllers (`@WebMvcTest`)
- Test edge cases for German grammar transformations

## Next Steps

1. Implement `GenderMode` enum with all transformation modes
2. Create DTOs for transformation requests/responses
3. Build `TransformController` with REST endpoints
4. Implement `OpenRouterClient` for AI integration
5. Create `PromptBuilder` for different gender modes
6. Add Redis caching service
7. Implement rule-based transformation engine

## License

[To be determined]
