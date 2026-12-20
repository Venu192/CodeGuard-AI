# Database Setup (PostgreSQL)

## Option A: Using Docker Compose (Recommended)
From the project root directory:
```powershell
docker compose up -d postgres
```
This automatically starts PostgreSQL 16 on `localhost:5432`, creates the `ai_code_review` database, and executes `init.sql`.

## Option B: Local PostgreSQL Installation on Windows
1. Install PostgreSQL 15 or 16 from https://www.postgresql.org/download/windows/
2. Open SQL Shell (`psql`) or pgAdmin 4.
3. Run:
   ```sql
   CREATE DATABASE ai_code_review;
   ```
4. Execute `init.sql`:
   ```powershell
   psql -U postgres -d ai_code_review -f database/init.sql
   ```
5. Update `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in your `.env` file.
