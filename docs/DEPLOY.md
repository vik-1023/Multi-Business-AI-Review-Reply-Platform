# Deploy Guide — Review Reply AI Platform

## 1. GitHub (source control)

```powershell
cd "c:\AiProject\Multi-Business AI Review Reply Platform"
git init
git add .
git status   # verify .env and application-local.yml are NOT listed
git commit -m "Initial commit: microservices review reply platform with Groq AI"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/review-reply-platform.git
git push -u origin main
```

**Never commit:** `.env`, `application-local.yml`, or API keys.

---

## 2. Docker (local / VPS production)

### Prerequisites
- Docker Desktop (Windows/Mac) or Docker Engine (Linux)
- `.env` file in project root (copy from `.env.example`)

```env
AI_PROVIDER=groq
GROQ_API_KEY=gsk_your_key_here
```

### Build and run

```bash
docker compose up --build -d
```

### URLs (local)

| Service   | URL |
|-----------|-----|
| Frontend  | http://localhost:3000 |
| API Gateway | http://localhost:2000 |
| Swagger (auth) | http://localhost:8081/swagger-ui/index.html |

### Default login
- **Username:** `superadmin`
- **Password:** `Admin@123`

### Health check

```bash
docker compose ps
curl http://localhost:2000/api/auth/health
```

### Stop

```bash
docker compose down
```

---

## 3. Live deploy options

### Option A — VPS (recommended for full microservices)

Best for: DigitalOcean, Hetzner, AWS EC2, Azure VM.

1. Create Ubuntu 22.04 VM (4 GB RAM minimum)
2. Install Docker + Docker Compose
3. Clone repo: `git clone https://github.com/YOUR_USERNAME/review-reply-platform.git`
4. Create `.env` with `GROQ_API_KEY` and strong `JWT_SECRET`
5. Run: `docker compose up --build -d`
6. Open firewall ports **80** (frontend) and **2000** (API) — or put **nginx** reverse proxy + SSL in front

**SSL (Let's Encrypt):** Use Caddy or nginx + certbot on the VPS pointing to `yourdomain.com` → frontend `:3000`.

### Option B — Railway

1. Push repo to GitHub
2. [railway.app](https://railway.app) → New Project → Deploy from GitHub
3. Add **MySQL** plugin (or external MySQL)
4. Deploy each service as separate Railway service from its `Dockerfile`, or use one Docker Compose deploy if your plan supports it
5. Set environment variables per service (see table below)

### Option C — Frontend only on Vercel + backend on VPS

1. Deploy backend stack on VPS (docker compose)
2. Build frontend with `VITE_API_URL=https://api.yourdomain.com`
3. Deploy `frontend/dist` to Vercel/Netlify

---

## 4. Required environment variables

| Variable | Services | Description |
|----------|----------|-------------|
| `GROQ_API_KEY` | ai-reply-service | Free AI from [console.groq.com](https://console.groq.com/keys) |
| `AI_PROVIDER` | ai-reply-service | `groq` (recommended), `mock`, `gemini`, `openai` |
| `JWT_SECRET` | all services | Same 256-bit secret everywhere |
| `SPRING_DATASOURCE_URL` | each service | MySQL JDBC URL for that service DB |
| `SPRING_DATASOURCE_PASSWORD` | each service | MySQL password |

---

## 5. Post-deploy checklist

- [ ] Login works (`superadmin` / `Admin@123` — change in production)
- [ ] Create business → add review → generate AI reply
- [ ] Approve reply → dashboard stats update
- [ ] Rotate default admin password
- [ ] Rotate API keys if ever exposed
- [ ] Enable HTTPS

---

## 6. CI (optional)

Add `.github/workflows/ci.yml` to run `mvn test` and `docker compose build` on every push to `main`.
