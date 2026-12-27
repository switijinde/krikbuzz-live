# Krikbuzz Live – System Architecture

## 1. Overview

Krikbuzz Live is a real-time cricket match centre developed using a Java Spring Boot backend and React frontend. It uses PostgreSQL for persistent storage and WebSocket for real-time match updates.

## 2. High-Level Architecture

```text
              USER / BROWSER
                    |
                    v
             REACT FRONTEND
                    |
          REST API / WebSocket
                    |
                    v
          SPRING BOOT BACKEND
                    |
       +------------+-------------+
       |            |             |
       v            v             v
   CONTROLLERS   SERVICES     SECURITY
       |            |             |
       +------------+-------------+
                    |
                    v
             JPA / HIBERNATE
                    |
                    v
             POSTGRESQL DB
                    |
                    v
              NEON CLOUD
```

## 3. Frontend Architecture

The React frontend provides:

- Login and user interface.
- Live match dashboard.
- Scoreboard and ball-by-ball feed.
- Prediction interface.
- Leaderboard.
- Fan chat.
- Ask the Match interface.

The frontend communicates with the backend using REST APIs and WebSocket.

## 4. Backend Architecture

The Spring Boot backend follows a layered architecture:

- **Controller Layer:** Handles incoming HTTP requests.
- **Service Layer:** Implements business logic.
- **Repository Layer:** Handles database operations using Spring Data JPA.
- **Entity Layer:** Defines database entities.
- **DTO Layer:** Transfers request and response data.
- **Security Layer:** Handles authentication and authorization.

## 5. Database

PostgreSQL is used for persistent data storage.

Main application data includes:

- Users
- Matches
- Ball updates
- Predictions
- Chat messages

Hibernate/JPA manages database operations.

## 6. Real-Time Match Updates

The match simulator generates ball updates at configured intervals of 3 seconds.

The backend:

1. Generates the next ball event.
2. Updates the match score.
3. Saves ball information in PostgreSQL.
4. Broadcasts updates through WebSocket.
5. The React frontend receives and displays updates.

## 7. Authentication and Security

- User registration and login.
- JWT-based authentication.
- Spring Security request authorization.
- Protected user operations.
- Role-based access for administrative operations.

## 8. AI Integration

Google Gemini API is integrated for:

- AI match commentary.
- Ask the Match questions.
- Fan chat moderation.

Fallback handling is included when the AI service is unavailable.

## 9. Deployment Architecture

| Component | Platform |
|---|---|
| Frontend | Render Static Site |
| Backend | Render Web Service |
| Database | Neon PostgreSQL |
| Source Code | GitHub |

## 10. Technology Stack

- Java 21
- Spring Boot
- React.js
- PostgreSQL
- Spring Data JPA
- Spring Security
- JWT
- WebSocket
- Google Gemini API
- Render
- Neon

## 11. Conclusion

Krikbuzz Live demonstrates full-stack application development with REST APIs, real-time communication, database persistence, authentication, match simulation and AI integration.
