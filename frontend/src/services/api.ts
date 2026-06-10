import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' }
})

// Attach JWT
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Handle 401
api.interceptors.response.use(
  res => res,
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

// ── Auth ──────────────────────────────────────────
export const authApi = {
  register: (data: RegisterRequest) => api.post('/auth/register', data),
  login: (data: LoginRequest) => api.post('/auth/login', data),
}

// ── Sessions ──────────────────────────────────────
export const sessionApi = {
  start: (data: CreateSessionRequest) => api.post('/sessions/start', data),
  submitAnswer: (sessionId: number, data: { answer: string }) =>
    api.post(`/sessions/${sessionId}/answer`, data),
  list: () => api.get('/sessions'),
  detail: (sessionId: number) => api.get(`/sessions/${sessionId}`),
  dashboard: () => api.get('/sessions/dashboard'),
}

// ── Users ─────────────────────────────────────────
export const userApi = {
  me: () => api.get('/users/me'),
  updateProfile: (data: UpdateProfileRequest) => api.put('/users/me', data),
}

// ── AI Chat ───────────────────────────────────────
export const aiApi = {
  chat: (data: { message: string; context?: string }) => api.post('/ai/chat', data),
}

// ── Types ─────────────────────────────────────────
export interface RegisterRequest {
  username: string; email: string; password: string;
  fullName?: string; targetRole?: string; experienceLevel?: string; techStack?: string;
}
export interface LoginRequest { usernameOrEmail: string; password: string; }
export interface CreateSessionRequest {
  topic: string; difficulty: string; sessionType: string; totalQuestions: number;
}
export interface UpdateProfileRequest {
  fullName?: string; targetRole?: string; experienceLevel?: string; techStack?: string;
}
export interface User {
  id: number; username: string; email: string; fullName?: string;
  targetRole?: string; experienceLevel?: string; techStack?: string;
}
export interface Session {
  id: number; topic: string; difficulty: string; sessionType: string;
  totalQuestions: number; correctAnswers: number; overallScore: number;
  feedback?: string; status: string; createdAt: string; completedAt?: string;
}
export interface QuestionResponse {
  questionNumber: number; totalQuestions: number; question: string;
  topic: string; difficulty: string; isLastQuestion: boolean;
}
export interface AnswerEvaluation {
  questionNumber: number; aiEvaluation: string; idealAnswer: string;
  score: number; tags: string[]; sessionComplete: boolean; nextQuestion?: string;
}
export interface DashboardStats {
  totalSessions: number; averageScore: number;
  strongestTopic?: string; weakestTopic?: string;
  recentSessions: Session[];
}
