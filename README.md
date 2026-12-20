# AI-Powered Code Review Agent (CodeGuard AI)

A complete, full-stack SaaS application for automated GitHub Pull Request code reviews powered by **Spring Boot 3**, **Spring AI (Anthropic Claude)**, **JavaParser**, **PostgreSQL**, and **React + Vite + Tailwind CSS**.

---

## Architecture Overview

```text
ai-code-review-agent/
├── backend/              # Java 25, Spring Boot 3.5.16, Spring Security (JWT), Spring AI, JavaParser
├── frontend/             # React 18, Vite 6, Tailwind CSS, Axios, Recharts, Lucide React
├── database/             # PostgreSQL schema initialization (init.sql) & setup notes
├── docker-compose.yml    # PostgreSQL + Backend + Frontend orchestration
├── .env.example          # Environment variable template
└── .gitignore
```

### Security Highlights
- **BCrypt** password hashing (cost 12) and stateless **JWT** authentication.
- **AES-256-GCM** encryption at rest for GitHub Personal Access Tokens and webhook secrets (with random IV per token).
- **HMAC-SHA256 (`X-Hub-Signature-256`)** constant-time verification for incoming GitHub webhooks.
- **Strict Grounding Validator** (`AiOutputValidator` + `DiffParser`) ensures AI findings reference only real files and diff line numbers.
- **Human-in-the-loop Publishing**: Review comments are never posted automatically to GitHub without explicit confirmation in the UI.
- **No secrets in frontend**: Anthropic keys, JWT secrets, and DB credentials live strictly in backend environment variables.

---

## Prerequisites (Windows)

1. **Java 25 LTS** (JDK) — verify with `java -version`
2. **Apache Maven 3.9+** — verify with `mvn -version`
3. **Node.js 18 or 20 LTS** & npm — verify with `node -v && npm -v`
4. **PostgreSQL 15/16** OR **Docker Desktop**
5. **Visual Studio Code** (recommended extensions: *Extension Pack for Java*, *Spring Boot Extension Pack*, *ES7+ React/Redux/React-Native snippets*, *Tailwind CSS IntelliSense*)

---

## 1. Extract & Open in VS Code

1. Download and extract `ai-code-review-agent.zip` to a folder such as `C:\Projects\ai-code-review-agent`.
2. Open VS Code &rarr; **File &rarr; Open Folder...** &rarr; select `C:\Projects\ai-code-review-agent`.
3. Open a PowerShell terminal in VS Code (`Ctrl + `` `).

---

## 2. Configure Environment Variables

Copy `.env.example` to `.env`:

```powershell
Copy-Item .env.example .env
```

Edit `.env` and fill in your real credentials:

| Variable | Description |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/ai_code_review` |
| `DB_USERNAME` | PostgreSQL username (default `postgres`) |
| `DB_PASSWORD` | PostgreSQL password |
| `JWT_SECRET` | Random secret string (minimum **32 characters**) |
| `TOKEN_ENCRYPTION_KEY` | Random string used to derive the AES-256 key for GitHub tokens |
| `ANTHROPIC_API_KEY` | Your Anthropic API key. If omitted and `AI_DEMO_FALLBACK=true`, reviews run in **DEMO/STATIC** mode using JavaParser/regex checks. |
| `ANTHROPIC_MODEL` | Claude model name (default `claude-sonnet-4-5`) |
| `GITHUB_TOKEN` | Optional fallback GitHub PAT (users can connect per-account in the UI) |
| `GITHUB_WEBHOOK_SECRET` | Secret matching your GitHub repository webhook setting |

> **Tip:** Generate a classic GitHub PAT at https://github.com/settings/tokens with `repo` scope (or fine-grained token with Pull Requests & Contents read/write).

---

## 3. Start PostgreSQL

### Option A: Docker Compose (Recommended)
```powershell
docker compose up -d postgres
```

### Option B: Local PostgreSQL
1. Create the database:
   ```sql
   CREATE DATABASE ai_code_review;
   ```
2. Run the schema script:
   ```powershell
   psql -U postgres -d ai_code_review -f database/init.sql
   ```

---

## 4. Run the Backend (Spring Boot)

Open a PowerShell terminal in `backend/`:

```powershell
cd backend

# Load environment variables from root .env (optional convenience)
Get-Content ..\.env | ForEach-Object {
  if ($_ -match '^\s*([^#][^=]+)=(.*)$') {
    [System.Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), "Process")
  }
}

mvn clean spring-boot:run
```

- Backend API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health Check: `http://localhost:8080/actuator/health`

Run backend tests:
```powershell
mvn test
```

---

## 5. Run the Frontend (React + Vite)

Open a second PowerShell terminal in `frontend/`:

```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```

- Frontend UI: `http://localhost:5173`

Build for production:
```powershell
npm run build
```

Run frontend tests:
```powershell
npm test
```

---

## 6. Run Everything with Docker Compose

To run PostgreSQL, Spring Boot backend, and React frontend together:

```powershell
docker compose up --build -d
```

- Frontend: `http://localhost:5173`
- Backend: `http://localhost:8080`
- PostgreSQL: `localhost:5432`

Stop containers:
```powershell
docker compose down
```

---

## 7. Using the Application

1. Open `http://localhost:5173/register` and create an account.
2. Navigate to **Connect GitHub** and paste your GitHub Personal Access Token (it is encrypted with AES-256-GCM before saving).
3. Click **Sync Repositories Now**.
4. Open a repository &rarr; click **Sync Open PRs**.
5. Click any Pull Request to view changed files and unified diffs.
6. Click **Start AI Review** to run static analysis + Spring AI (Anthropic Claude) review.
7. Review findings filtered by severity (`All`, `Critical`, `High`, `Medium`, `Low`) or by file.
8. Copy suggested fixes, export the Markdown report, or click **Publish to GitHub** to post the review summary and verified inline comments after confirmation.

---

## 8. Key API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/register` | Register new user |
| `POST` | `/api/auth/login` | Login and obtain JWT |
| `GET` | `/api/auth/me` | Current user profile |
| `GET` | `/api/dashboard/stats` | Dashboard metrics & 14-day chart |
| `POST` | `/api/github/connect` | Encrypt & store GitHub PAT |
| `POST` | `/api/github/repositories/sync` | Sync repositories from GitHub |
| `GET` | `/api/github/repositories/{id}/branches` | List repository branches |
| `POST` | `/api/github/repositories/{id}/pulls/sync` | Sync Pull Requests |
| `GET` | `/api/github/pulls/{prId}/files` | Fetch PR changed files & diffs |
| `POST` | `/api/reviews/pull-requests/{prId}/start` | Run AI code review |
| `GET` | `/api/reviews/{reviewId}` | Get review & findings |
| `POST` | `/api/reviews/{reviewId}/publish` | Publish confirmed review to GitHub |
| `GET` | `/api/reviews/{reviewId}/export` | Download Markdown review report |
| `GET` | `/api/history` | Audit history |
| `POST` | `/api/webhooks/github` | Verified GitHub webhook receiver |

---

## 9. Troubleshooting

- **`JWT_SECRET must be at least 32 bytes long`**: Ensure `JWT_SECRET` in `.env` has 32+ characters.
- **`Connection refused: localhost:5432`**: Start PostgreSQL (`docker compose up -d postgres` or Windows Services &rarr; `postgresql-x64`).
- **GitHub 401/403 errors**: Regenerate your PAT with `repo` scope (classic) or Pull Requests Read/Write permission (fine-grained).
- **422 when publishing inline comments**: If the PR branch received new commits after your review ran, re-run **Start Review** or uncheck **Include inline comments** to post summary only.
- **Anthropic key not configured**: Leave `AI_DEMO_FALLBACK=true` to test with the built-in deterministic static/security analyzer, or set a valid `ANTHROPIC_API_KEY` for live Claude analysis.
