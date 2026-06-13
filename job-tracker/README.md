# Job Application Tracker

Track every job you apply to — with a Kanban board, stats dashboard, and email follow-up reminders.

Built with **Java Spring Boot** (backend) + **React + Vite** (frontend).

---

## Features

| Feature | Details |
|---|---|
| JWT Auth | Register / Login / Logout with Bearer token |
| Add Jobs | Company, role, URL, salary, location, status, notes |
| Dashboard | Search + filter by status, paginated list |
| Kanban Board | Drag-and-drop cards across status columns |
| Stats Page | Response rate, offer rate, bar chart breakdown |
| Follow-up Reminders | Set a date → email sent at 9 AM via Spring Scheduler |
| Recent Activity | Last 5 updated applications |

---

## Project Structure

```
job-tracker/          ← Spring Boot backend
├── src/main/java/com/jobtracker/
│   ├── controller/   ← AuthController, JobController
│   ├── service/      ← AuthService, JobService, EmailService
│   ├── scheduler/    ← FollowUpScheduler (runs daily at 9AM)
│   ├── entity/       ← User, JobApplication, ApplicationStatus
│   ├── repository/   ← UserRepository, JobApplicationRepository
│   ├── security/     ← JwtUtils, JwtAuthFilter, UserDetailsServiceImpl
│   ├── dto/          ← AuthDto, JobDto
│   └── config/       ← SecurityConfig (CORS + JWT chain)
└── src/main/resources/application.properties

job-tracker-ui/       ← React + Vite frontend
└── src/
    ├── api/          ← axios.js (JWT interceptor)
    ├── context/      ← AuthContext.jsx
    ├── components/   ← Navbar, JobCard, StatusBadge, StatCard
    └── pages/        ← LoginPage, RegisterPage, Dashboard,
                         KanbanPage, StatsPage, JobFormPage
```

---

## Quick Start

### Prerequisites
- Java 17+, Maven 3.8+
- MySQL 8+
- Node.js 18+

---

### Step 1 — Set up MySQL

```sql
-- MySQL will auto-create the DB, but you can also create it manually:
CREATE DATABASE job_tracker;
```

### Step 2 — Configure backend

Edit `job-tracker/src/main/resources/application.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

# Email (optional — skip if you don't need reminders)
spring.mail.username=your_email@gmail.com
spring.mail.password=your_gmail_app_password
```

> To get a Gmail App Password:
> Google Account → Security → 2-Step Verification → App Passwords

### Step 3 — Run backend

```bash
cd job-tracker
mvn spring-boot:run
# Running on http://localhost:8080
```

### Step 4 — Run frontend

```bash
cd job-tracker-ui
npm install
npm run dev
# Running on http://localhost:3000
```

### Step 5 — Open browser

```
http://localhost:3000
```

Register a new account and start adding your applications!

### Docker Compose

From the repository root, you can start the full stack with:

```bash
docker compose up --build
```

This starts MySQL, the Spring Boot backend on `http://localhost:8080`, and the frontend on `http://localhost:3000`.

---

## API Reference

### Auth
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login, returns JWT |

### Jobs (all require `Authorization: Bearer <token>`)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/jobs` | List all (supports `?keyword=` and `?status=`) |
| POST | `/api/jobs` | Create new application |
| GET | `/api/jobs/{id}` | Get single job |
| PUT | `/api/jobs/{id}` | Full update |
| PATCH | `/api/jobs/{id}/status` | Status-only update (Kanban) |
| DELETE | `/api/jobs/{id}` | Delete |
| GET | `/api/jobs/stats` | Counts + response rate + offer rate |
| GET | `/api/jobs/recent` | Last 5 updated jobs |

---

## Interview Talking Points

**Spring Scheduler**
- `@EnableScheduling` on main class + `@Scheduled(cron = "0 0 9 * * *")` on the method
- Checks every morning for jobs whose `followUpDate <= today` and `followUpSent = false`
- Sends email via JavaMailSender, then marks `followUpSent = true`

**PATCH vs PUT**
- `PUT /jobs/{id}` does a full update (all fields)
- `PATCH /jobs/{id}/status` only changes the status — used by Kanban drag-and-drop for efficiency

**Optimistic UI on Kanban**
- Card status updated in React state immediately on drop, before API call returns
- If API fails, state is reverted — gives snappy UX with fallback safety

**JWT flow**
- Token generated on login, stored in `localStorage`
- Axios interceptor attaches `Authorization: Bearer <token>` to every request
- Spring's `JwtAuthFilter` validates it on every request before controllers run

---

## What to add next

- [ ] Export to CSV / Excel (Apache POI)
- [ ] Interview notes with date, round, interviewer name
- [ ] Timeline view per application
- [ ] Google OAuth login
- [x] Docker + docker-compose for one-command startup
