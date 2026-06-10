# 🎯 AI Interview Preparation Platform

A full-stack AI-powered interview preparation platform built with **Java Spring Boot**, **React 18 TypeScript**, **LangChain4j/GPT-4**, and **hybrid PostgreSQL/MongoDB** storage.

---

## 🏗 Architecture

```
interview-prep-platform/
├── src/                          # Java Spring Boot backend
│   └── main/java/com/interviewprep/
│       ├── config/               # Security, LangChain4j, CORS, Jackson
│       ├── controller/           # REST API endpoints
│       ├── service/              # Business logic + AI service
│       ├── model/                # JPA (PostgreSQL) + MongoDB entities
│       ├── repository/           # Spring Data repositories
│       ├── security/             # JWT filter + UserDetailsService
│       └── dto/                  # Request/response DTOs
├── frontend/                     # React 18 TypeScript frontend
│   └── src/
│       ├── pages/                # Route-level components
│       ├── components/           # Reusable UI components
│       ├── services/api.ts       # Axios API client
│       └── context/              # Auth context
├── docker-compose.yml            # One-command local environment
├── Dockerfile                    # Backend container
└── pom.xml                       # Maven dependencies
```

## 🚀 Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2 |
| AI/LLM | LangChain4j 0.27, OpenAI GPT-4 |
| Security | Spring Security, JWT (jjwt 0.12) |
| Primary DB | PostgreSQL 15 (sessions, users) |
| Document DB | MongoDB 7 (full Q&A conversations) |
| Frontend | React 18, TypeScript, Vite |
| Styling | Tailwind CSS 3 |
| HTTP | Axios with interceptors |

---

## ⚙️ Setup

### Prerequisites
- Java 17+
- Maven 3.9+
- Node.js 18+
- Docker & Docker Compose (recommended)
- OpenAI API key

### Option 1 — Docker Compose (recommended)

```bash
# Clone / unzip the project
cd interview-prep-platform

# Set your API key
export OPENAI_API_KEY=sk-...

# Start all services (PostgreSQL, MongoDB, Spring Boot backend)
docker-compose up -d

# Start the frontend separately
cd frontend
npm install
npm run dev
```

Backend: http://localhost:8080  
Frontend: http://localhost:3000

---

### Option 2 — Manual Setup

**1. Start databases**
```bash
# PostgreSQL
docker run -d --name pg -e POSTGRES_DB=interviewprep \
  -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=password \
  -p 5432:5432 postgres:15-alpine

# MongoDB
docker run -d --name mongo -p 27017:27017 mongo:7-jammy
```

**2. Configure `src/main/resources/application.properties`**
```properties
langchain4j.openai.api-key=sk-YOUR_KEY_HERE
```

**3. Build and run backend**
```bash
mvn clean spring-boot:run
```

**4. Start frontend**
```bash
cd frontend
npm install
npm run dev
```

---

## 📡 REST API Reference

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login, get JWT |

### Sessions
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/sessions/start` | Start new interview session |
| POST | `/api/sessions/{id}/answer` | Submit answer, get evaluation |
| GET | `/api/sessions` | List all user sessions |
| GET | `/api/sessions/{id}` | Get session with full Q&A |
| GET | `/api/sessions/dashboard` | Dashboard stats |

### Users
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users/me` | Get profile |
| PUT | `/api/users/me` | Update profile |

### AI Chat
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/ai/chat` | Ask the AI mentor |

---

## 🔑 Key Features

- **AI Question Generation** — GPT-4 generates unique, context-aware questions per topic, difficulty, and experience level
- **Smart Answer Evaluation** — JSON-structured AI feedback with score (0-10), ideal answer, and concept tags
- **Session Memory** — Avoids repeating questions within a session
- **Hybrid Storage** — PostgreSQL for structured session metadata; MongoDB for full Q&A conversations
- **JWT Auth** — Stateless security with role-based access
- **Dashboard** — Score trends, session history, topic breakdown
- **Session Review** — Full replay of any completed interview with AI annotations

## 🌱 Extend It

- Add WebSocket for real-time streaming AI responses
- Voice input support with Web Speech API
- Resume upload → auto-generate targeted questions
- Leaderboards and streak tracking
- Export session PDF report
