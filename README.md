# PipelinePulse

A small recruitment tracker. Candidates sign up, apply to open jobs and follow their applications. Recruiters review applications, schedule interviews and make the final decision.

Built with Spring Boot, MySQL, Vue 3 and PrimeVue.

## What you need

- Java 25 or newer
- Node 22.18 or newer (or 24.12 or newer)
- MySQL 8 or newer, running on port 3306

## Setup

1. Go to `backend/src/main/resources` and copy `application-example.properties` to `application-local.properties`.
2. Fill in your MySQL username and password, and a JWT secret of at least 32 characters.

The database `pipelinepulse` and its tables are created the first time the backend starts. Sample data is added at the same time.

## Run

Backend, on http://localhost:8080:

```
cd backend
./mvnw spring-boot:run
```

On Windows Command Prompt use `mvnw.cmd spring-boot:run`.

Frontend, on http://localhost:5173:

```
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 in the browser.

## Sample logins

| Role | Email | Password |
|---|---|---|
| Admin | admin@pipelinepulse.com | Admin@123 |
| Recruiter | ravi@pipelinepulse.com | Recruiter@123 |
| Recruiter | neha@pipelinepulse.com | Recruiter@123 |
| Candidate | priya.patel@example.com | Candidate@123 |

All sample candidates use the same password. These logins are for local use only.

## Folders

```
backend/src/main/java/com/example/Pipelinepulse
  config       security, login filter, sample data
  controller   API endpoints
  service      main logic
  repository   database queries
  entity       database tables as classes
  dto          request and response classes
  exception    error messages
backend/src/main/resources/db/migration   SQL files that create the tables

frontend/src
  views        pages
  components   parts used by the pages
  layouts      page frame with the menu
  services     API calls
  composables  small helpers shared by pages (messages, forms, jobs, skills)
  types.ts     the shape of the data we send and receive
  stores       logged-in user and unread count
  router       page addresses and access rules
```

## Start again with fresh sample data

Stop the backend, run `DROP DATABASE pipelinepulse;` in MySQL and start the backend again. This deletes everything in that database.
