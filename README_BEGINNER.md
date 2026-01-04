# Beginner Guide (VibeCode)

This file explains the flow of this project in simple words.

## What this app is
- Frontend: Angular (the UI you see in the browser).
- Backend: Spring Boot (the server that handles requests).
- Database: PostgreSQL (where we store users and profiles).

## Core pages (routes)
- `/` = Login / Signup
- `/home` = Home page after login
- `/profile` = Create a profile (only if you do not have one yet)
- `/profile/:id` = View your saved profile

## Core APIs (backend endpoints)
- `POST /api/auth/signup` = create a new user
- `POST /api/auth/login` = log in
- `POST /api/auth/logout` = log out
- `GET /api/auth/me` = check who is logged in
- `POST /api/profiles` = save a profile (text + resume file)
- `GET /api/profiles/{id}` = read saved profile (details)
- `GET /api/profiles/{id}/resume` = download the resume file
- `GET /api/profiles/me` = read the logged-in user's profile

## How data flows (simple story)
1) User signs up or logs in.
2) Backend creates a session and stores `userId` in it.
3) Frontend navigates to `/home`.
4) When user clicks Profile:
   - Frontend asks the backend "Do I already have a profile?"
   - If yes, go to `/profile/:id`
   - If no, go to `/profile`
5) When user saves a profile:
   - Frontend sends text fields + resume file together
   - Backend saves them in Postgres
   - Frontend redirects to `/profile/:id`

## Important beginner concepts (short)
- **Session**: a server-side memory of who is logged in (kept using a cookie).
- **CORS**: allows the frontend (localhost:some-port) to call the backend.
- **Multipart form**: how we send files and text in one request.
- **One user, one profile**: backend prevents creating two profiles for one user.
- **LOB (large object)**: the resume file is stored as bytes in Postgres.

## Database tables (simple)
- `users` table
  - `id`, `email`, `password_hash`
- `profiles` table
  - profile fields + `resume_data` + `user_id`

## Where to look in code (beginner map)
- Backend auth: `src/main/java/com/vibecode/vibecode/auth/`
- Backend profiles: `src/main/java/com/vibecode/vibecode/profile/`
- Frontend login page: `frontend/src/app/pages/login/`
- Frontend profile pages: `frontend/src/app/pages/profile/` and `frontend/src/app/pages/profile-detail/`
- Frontend home page: `frontend/src/app/pages/home/`

## Typical run steps
1) Start Postgres.
2) Backend:
   - `.\mvnw spring-boot:run`
3) Frontend:
   - `cd frontend`
   - `npm start`

