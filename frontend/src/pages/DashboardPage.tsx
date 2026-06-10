import React, { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { sessionApi, DashboardStats, Session } from '../services/api'
import { useAuth } from '../context/AuthContext'
import { Target, Trophy, TrendingUp, PlusCircle, ChevronRight, Clock } from 'lucide-react'
import clsx from 'clsx'

const difficultyColor: Record<string, string> = {
  easy: 'bg-emerald-500/20 text-emerald-400',
  medium: 'bg-amber-500/20 text-amber-400',
  hard: 'bg-red-500/20 text-red-400',
}

const statusColor: Record<string, string> = {
  COMPLETED: 'bg-emerald-500/20 text-emerald-400',
  IN_PROGRESS: 'bg-blue-500/20 text-blue-400',
  PENDING: 'bg-slate-500/20 text-slate-400',
}

function ScoreRing({ score }: { score: number }) {
  const r = 36; const c = 2 * Math.PI * r
  const offset = c - (score / 100) * c
  const color = score >= 70 ? '#10b981' : score >= 50 ? '#f59e0b' : '#ef4444'
  return (
    <svg width="90" height="90" className="-rotate-90">
      <circle cx="45" cy="45" r={r} fill="none" stroke="#1e293b" strokeWidth="6" />
      <circle cx="45" cy="45" r={r} fill="none" stroke={color} strokeWidth="6"
        strokeDasharray={c} strokeDashoffset={offset} strokeLinecap="round"
        style={{ transition: 'stroke-dashoffset 1s ease' }} />
      <text x="45" y="45" textAnchor="middle" dominantBaseline="middle"
        className="rotate-90" fill={color} fontSize="16" fontWeight="600"
        style={{ transform: 'rotate(90deg)', transformOrigin: '45px 45px' }}>
        {Math.round(score)}
      </text>
    </svg>
  )
}

export default function DashboardPage() {
  const { user } = useAuth()
  const [stats, setStats] = useState<DashboardStats | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    sessionApi.dashboard()
      .then(r => setStats(r.data))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return (
    <div className="flex items-center justify-center h-64">
      <div className="w-8 h-8 border-2 border-brand-500 border-t-transparent rounded-full animate-spin" />
    </div>
  )

  return (
    <div className="max-w-6xl mx-auto fade-in">
      {/* Header */}
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-bold text-white">
            Welcome back, {user?.fullName?.split(' ')[0] || user?.username} 👋
          </h1>
          <p className="text-slate-400 mt-1">
            {user?.targetRole ? `Preparing for ${user.targetRole}` : 'Ready to practise?'}
          </p>
        </div>
        <Link to="/sessions/new" className="btn-primary flex items-center gap-2">
          <PlusCircle size={18} />
          New Interview
        </Link>
      </div>

      {/* Stats cards */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-8">
        <div className="card p-5 flex items-center gap-4">
          <div className="w-12 h-12 rounded-xl bg-brand-500/20 flex items-center justify-center">
            <Target size={22} className="text-brand-400" />
          </div>
          <div>
            <p className="text-slate-400 text-sm">Total Sessions</p>
            <p className="text-2xl font-bold text-white">{stats?.totalSessions ?? 0}</p>
          </div>
        </div>
        <div className="card p-5 flex items-center gap-4">
          <div className="w-12 h-12 rounded-xl bg-emerald-500/20 flex items-center justify-center">
            <Trophy size={22} className="text-emerald-400" />
          </div>
          <div>
            <p className="text-slate-400 text-sm">Avg Score</p>
            <p className="text-2xl font-bold text-white">
              {stats?.averageScore ? Math.round(stats.averageScore) : 0}
              <span className="text-sm text-slate-400">/100</span>
            </p>
          </div>
        </div>
        <div className="card p-5 flex items-center gap-4">
          <div className="w-12 h-12 rounded-xl bg-purple-500/20 flex items-center justify-center">
            <TrendingUp size={22} className="text-purple-400" />
          </div>
          <div>
            <p className="text-slate-400 text-sm">Tech Stack</p>
            <p className="text-sm font-semibold text-white truncate max-w-[130px]">
              {user?.techStack || 'Not set'}
            </p>
          </div>
        </div>
      </div>

      {/* Recent sessions */}
      <div className="card p-6">
        <h2 className="text-lg font-semibold text-white mb-4">Recent Sessions</h2>
        {!stats?.recentSessions?.length ? (
          <div className="text-center py-10">
            <p className="text-slate-400 mb-4">No sessions yet. Start your first interview!</p>
            <Link to="/sessions/new" className="btn-primary inline-flex items-center gap-2">
              <PlusCircle size={18} /> Start Interview
            </Link>
          </div>
        ) : (
          <div className="space-y-3">
            {stats.recentSessions.map((s: Session) => (
              <Link key={s.id} to={`/sessions/${s.id}`}
                className="flex items-center gap-4 p-4 rounded-xl bg-slate-800/50 hover:bg-slate-800
                           border border-slate-700/50 hover:border-slate-600 transition-all group">
                {s.overallScore != null ? (
                  <div className="flex-shrink-0">
                    <ScoreRing score={s.overallScore} />
                  </div>
                ) : (
                  <div className="w-[90px] h-[90px] flex items-center justify-center flex-shrink-0">
                    <Clock size={28} className="text-slate-600" />
                  </div>
                )}
                <div className="flex-1 min-w-0">
                  <p className="font-semibold text-white">{s.topic}</p>
                  <div className="flex items-center gap-2 mt-1 flex-wrap">
                    <span className={clsx('badge', difficultyColor[s.difficulty] || 'bg-slate-700 text-slate-300')}>
                      {s.difficulty}
                    </span>
                    <span className={clsx('badge', statusColor[s.status])}>
                      {s.status.replace('_', ' ')}
                    </span>
                    <span className="text-xs text-slate-500">
                      {s.sessionType} · {s.totalQuestions}Q
                    </span>
                  </div>
                  <p className="text-xs text-slate-500 mt-1">
                    {new Date(s.createdAt).toLocaleDateString()}
                  </p>
                </div>
                <ChevronRight size={18} className="text-slate-600 group-hover:text-slate-300 flex-shrink-0" />
              </Link>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
