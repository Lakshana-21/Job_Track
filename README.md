# JobTrack

A Java full-stack job application tracker built with Spring Boot, React, and H2 (development database).

## Features
- Create, view, update, and delete job applications
- Track company, role, location, application date, status, and notes
- Search by company or role and filter by status
- Dashboard totals and status breakdown
- Responsive React interface
- REST API with server-side validation

## Tech stack
- Java 17, Spring Boot 3, Spring Data JPA, Bean Validation
- React 18, Vite, plain CSS
- H2 file database for local development; MySQL configuration documented below
- Maven, npm, GitHub Actions

## Run locally
Requirements: JDK 17+, Maven 3.9+, Node.js 18+.

### Backend
```bash
cd backend
mvn spring-boot:run
```
API: http://localhost:8080/api/applications  
H2 console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/jobtrack`, user: `sa`, blank password)

### Frontend
In a second terminal:
```bash
cd frontend
npm install
npm run dev
```
Open the Vite URL shown in the terminal (normally http://localhost:5173).

## API endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/applications | List applications; optional `search` and `status` query params |
| GET | /api/applications/{id} | Get one application |
| POST | /api/applications | Create an application |
| PUT | /api/applications/{id} | Update an application |
| DELETE | /api/applications/{id} | Delete an application |
| GET | /api/applications/dashboard | Get dashboard counts |

Allowed statuses: `APPLIED`, `IN_REVIEW`, `INTERVIEW`, `OFFER`, `REJECTED`.

## MySQL (optional)
Create a database named `jobtrack`, then set environment variables:
```bash
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/jobtrack
SPRING_DATASOURCE_USERNAME=your_username
SPRING_DATASOURCE_PASSWORD=your_password
SPRING_JPA_HIBERNATE_DDL_AUTO=update
```
Do not commit real credentials.

## Build and test
```bash
cd backend && mvn test
cd ../frontend && npm install && npm run build
```
