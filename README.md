# Booking Service API

A RESTful web service for managing property bookings and blocks built with Spring Boot 3.2, Java 21, and H2 in-memory database.

## Features

- **Booking Management**: Create, read, update, delete, cancel, and rebook property bookings
- **Block Management**: Create, read, update, and delete property blocks
- **Guest Management**: Manage guest information
- **Overlap Detection**: Prevents double-booking and conflicts with blocked periods
- **Validation**: Input validation and business logic validation
- **Database Migration**: Automatic schema creation and sample data population using Flyway
- **API Documentation**: Swagger/OpenAPI documentation with interactive UI
- **Transaction Management**: Transactional operations for data consistency

## Technology Stack

- **Java**: 21
- **Framework**: Spring Boot 3.2.0
- **Database**: H2 (in-memory)
- **ORM**: Hibernate JPA
- **Database Migration**: Flyway
- **Mapping**: MapStruct
- **Validation**: Bean Validation (Jakarta)
- **Build Tool**: Maven
- **Documentation**: Springdoc OpenAPI (Swagger 3.0)
- **Utilities**: Lombok

## Prerequisites

- Java 21 or later
- Maven 3.8.0 or later

## Building the Project

```bash
mvn clean install
```

## Running the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Database Initialization

The database is automatically initialized on application startup using Flyway migrations:

- **V1__Create_initial_schema.sql**: Creates tables for guests, bookings, and blocks
- **V2__Insert_sample_data.sql**: Populates the database with sample data

## API Documentation

Interactive API documentation is available via Swagger UI:

- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/api-docs`

## H2 Database Console

Access the H2 database console for debugging:

- **URL**: `http://localhost:8080/h2-console`
- **Database URL**: `jdbc:h2:mem:bookingdb`
- **Username**: `sa`
- **Password**: (empty)