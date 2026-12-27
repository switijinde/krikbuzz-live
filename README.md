# 🏏 Krikbuzz Live – Real-Time Cricket Match Centre

Krikbuzz Live is a full-stack cricket match centre built using Java Spring Boot and React. It provides live cricket scores, real-time ball-by-ball updates, match predictions, fan chat, leaderboard and AI-powered match assistance.

## 🚀 Live Demo

- **Frontend:** https://krikbuzz-live-frontend-t2pj.onrender.com
- **Backend:** https://krikbuzz-live-backend-k24t.onrender.com
- **GitHub:** https://github.com/switijinde/krikbuzz-live

## ✨ Features

- User registration and login with JWT authentication.
- Real-time cricket score updates using WebSocket.
- Live ball-by-ball commentary.
- Automatic match simulation every 3 seconds.
- Match predictions for users.
- Leaderboard.
- Fan chat with message moderation.
- AI-powered match commentary and Ask the Match.
- PostgreSQL database integration.
- Responsive React frontend.

## 🛠️ Technology Stack

**Backend**
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA / Hibernate
- PostgreSQL
- JWT Authentication
- WebSocket
- Maven

**Frontend**
- React.js
- Vite
- JavaScript
- CSS

**AI Integration**
- Google Gemini API

**Deployment**
- Render
- Neon PostgreSQL
- GitHub

## 🏗️ Project Structure

```text
krikbuzz-live/
│
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend/
│   ├── src/
│   ├── package.json
│   └── index.html
│
├── README.md
└── ARCHITECTURE.md
```

## ⚙️ Run Locally

### Backend

1. Clone the repository:

```bash
git clone https://github.com/switijinde/krikbuzz-live.git
cd krikbuzz-live/backend
```

2. Configure PostgreSQL database and environment variables.

3. Run the backend:

```bash
mvn spring-boot:run
```

Backend runs on `http://localhost:8080`.

### Frontend

1. Open another terminal:

```bash
cd krikbuzz-live/frontend
npm install
```

2. Configure the backend URL in the frontend environment:

```env
VITE_API_URL=http://localhost:8080
```

3. Start the frontend:

```bash
npm run dev
```

Frontend runs on `http://localhost:5173`.

## 🔐 Environment Variables

Configure these variables securely before running the backend:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `GEMINI_API_KEY` (optional)

Never commit passwords, API keys or JWT secrets to GitHub.

## 🔌 Main API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Health check |
| POST | `/api/auth/signup` | User registration |
| POST | `/api/auth/login` | User login |
| GET | `/api/matches` | Get matches |
| GET | `/api/matches/{id}/balls` | Get ball updates |
| WebSocket | `/ws?matchId={id}&since={seq}` | Real-time updates |

Additional APIs support predictions, leaderboard, chat, AI assistance and match simulation.

## 📡 Real-Time Architecture

The backend generates cricket ball updates and stores match information in PostgreSQL. WebSocket broadcasts updates to connected frontend clients, allowing the live scoreboard and ball-by-ball feed to refresh in real time.

## 🤖 AI Features

Google Gemini integration supports match commentary, match-related questions and chat moderation. The application also includes fallback handling when the AI service is unavailable.

## 👩‍💻 Developer

**Switi Jinde**

Full Stack Developer

GitHub: https://github.com/switijinde

---

© 2026 Krikbuzz Live
