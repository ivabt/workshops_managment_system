# Workshop Management System

A web-based Workshop Management System developed using Java and Spring Boot.

## Technologies Used
- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Thymeleaf
- PostgreSQL
- H2 Database
- Maven

## Features
- User authentication and authorization.
- Role-based access control.
- Three different roles: USER, INSTRUCTOR and ADMIN.
- Workshop browsing and registration.
- Instructor functionalities for managing workshops.
- Administrative functionalities for managing the system.

## Demo Accounts

The application includes predefined accounts for testing:

| Role | Username | Password |
|---|---|---|
| USER | user1 | user1 |
| USER | user2 | user2 |
| INSTRUCTOR | petar.petrovski | instructor |
| INSTRUCTOR | ana.angelevska | instructor |
| INSTRUCTOR | marko.markovski | instructor |
| ADMIN | admin | admin |

These accounts are intended for demonstration purposes only.

## Database Configuration

The project supports two Spring Boot profiles:

- **DEV:** Uses an H2 in-memory database.
- **PROD:** Uses PostgreSQL.

The default profile is DEV.

## Running the Application

1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Make sure Java and Maven are installed.
4. Run the Spring Boot application.
5. Open the application in your browser.

