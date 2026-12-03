# College Document Automation Portal

A full-stack academic document workflow application reconstructed from the requirements in the BE project presentation.

## Technology
- Frontend: React + Vite + JavaScript
- Backend: Java 17 + Spring Boot 3 + Spring Security + JWT
- Database: MySQL
- File storage: local `uploads/` directory (can later be replaced by AWS S3)

## Roles and workflow
- **STUDENT**: register/login, upload documents, view own submissions and status.
- **FACULTY**: review submitted documents, approve/reject and add comments.
- **ADMIN**: view all submissions and manage the workflow.
- Statuses: `PENDING`, `APPROVED`, `REJECTED`.

## Run locally

### 1. Database
Create a MySQL database (or use Docker Compose):
```sql
CREATE DATABASE college_portal;
```
Update `backend/src/main/resources/application.properties` if your MySQL username/password differ.

### 2. Backend
Requires JDK 17+ and Maven.
```bash
cd backend
mvn spring-boot:run
```
API runs at `http://localhost:8080`.

### 3. Frontend
Requires Node.js 18+.
```bash
cd frontend
npm install
npm run dev
```
Open the Vite URL shown in the terminal (normally `http://localhost:5173`).

## First admin / faculty accounts
For safety, public registration creates **STUDENT** accounts only. To create a faculty/admin account, register a normal account and update its role in MySQL:
```sql
UPDATE users SET role='ADMIN' WHERE email='your-email@example.com';
UPDATE users SET role='FACULTY' WHERE email='faculty@example.com';
```
Log out and log in again after changing a role so the new JWT contains the updated role.

## Main API
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/documents/my`
- `POST /api/documents` (multipart field `file`, plus `title`, `documentType`, optional `description`)
- `GET /api/documents` (faculty/admin)
- `GET /api/documents/{id}/download`
- `PATCH /api/documents/{id}/review` (JSON: `status`, `reviewComment`)

All endpoints except register/login require `Authorization: Bearer <token>`.

## Notes before publishing
- This is an educational starter implementation based on the project presentation, not a recovered copy of the original team's source code.
- Change the JWT secret and database credentials before deployment.
- For production, use managed object storage, HTTPS, malware scanning, file-size policies, audit logging, email notifications, rate limiting and stronger account provisioning.
- Never commit real student documents, passwords, `.env` files or production secrets.
