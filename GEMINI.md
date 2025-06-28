# Gemini Code Assistant Configuration

This file helps Gemini understand the project's conventions and provides context for better assistance.

## Project Overview

This is the Rebike API, a Java Spring Boot application for a bike rental service. It seems to manage bikes, partners, customers, transactions, and authentication.

## Tech Stack

*   **Language:** Java
*   **Framework:** Spring Boot
*   **Build Tool:** Maven
*   **Database:** (Not specified, but likely using Spring Data JPA)
*   **Authentication:** JWT

## Key Commands

*   **Build the project:** `./mvnw clean install`
*   **Run the application:** `./mvnw spring-boot:run`
*   **Run tests:** `./mvnw test`

## Coding Style & Conventions

*   **Package Structure:** The project follows a standard feature-based package structure (e.g., `controller`, `service`, `repository`, `entity`).
*   **Naming Conventions:** Use standard Java naming conventions (e.g., `CamelCase` for classes, `camelCase` for methods and variables).
*   **DTOs:** Use Data Transfer Objects (DTOs) for request and response bodies, as seen in the `dto` package.
*   **Responses:** Use the `CommonResponse` wrapper for consistent API responses.
*   **Error Handling:** (Not fully clear, but assume standard Spring Boot exception handling).
*   **Dependencies:** Manage dependencies through the `pom.xml` file.

## Important Files

*   `pom.xml`: Project dependencies and build configuration.
*   `src/main/resources/application.properties`: Application configuration.
*   `src/main/java/com/doaibu/rebikeapi/config/SecurityConfig.java`: Security and JWT configuration.
*   `rebike_api_docs.md`: API documentation.
