import React, { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { sessionApi } from '../services/api'
import { ArrowLeft, CheckCircle2, XCircle } from 'lucide-react'
import clsx from 'clsx'

export default function SessionDetailPage() {
  const { sessionId } = useParams<{ sessionId: string }>()
  const [session, setSession] = useState<any>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    sessionApi.detail(Number(sessionId))
      .then(r => setSession(r.data))
      .finally(() => setLoading(false))
  }, [sessionId])

  if (loading) return (
    <div className="flex items-center justify-center h-64">
      <div className="w-8 h-8 border-2 border-brand-500 border-t-transparent rounded-full animate-spin" />
    </div>
  )
  if (!session) return <p className="text-slate-400">Session not found.</p>

  return (
    <div className="max-w-3xl mx-auto fade-in">
      <Link to="/dashboard" className="flex items-center gap-2 text-slate-400 hover:text-white mb-6 transition-colors">
        <ArrowLeft size={18} /> Back to Dashboard
      </Link>

      <div className="card p-6 mb-6">
        <div className="flex items-start justify-between flex-wrap gap-4">
          <div>
            <h1 className="text-xl font-bold text-white">{session.topic}</h1>
            <div className="flex gap-2 mt-2 flex-wrap">
              <span className="badge bg-brand-500/20 text-brand-400 capitalize">{session.sessionType}</span>
              <span className="badge bg-slate-700 text-slate-300 capitalize">{session.difficulty}</span>
              <span className="badge bg-emerald-500/20 text-emerald-400">{session.status}</span>
            </div>
          </div>
          {session.overallScore != null && (
            <div className="text-center">
              <p className="text-4xl font-bold text-white">{Math.round(session.overallScore)}</p>
              <p className="text-sm text-slate-400">/ 100</p>
            </div>
          )}
        </div>

        {session.feedback && (
          <div className="mt-5 p-4 bg-slate-800/50 rounded-xl border border-slate-700/50">
            <p className="text-sm font-semibold text-slate-300 mb-1">AI Feedback</p>
            <p className="text-sm text-slate-400 leading-relaxed">{session.feedback}</p>
          </div>
        )}
      </div>

      {session.questionAnswers?.length > 0 && (
        <div className="space-y-4">
          <h2 className="font-semibold text-white text-lg">Question Review</h2>
          {session.questionAnswers.map((qa: any, i: number) => (
            <div key={i} className="card p-5">
              <div className="flex items-start justify-between gap-4 mb-3">
                <p className="font-medium text-white text-sm leading-relaxed flex-1">
                  <span className="text-slate-500 mr-2">Q{qa.questionNumber}.</span>
                  {qa.question}
                </p>
                <div className="flex items-center gap-1.5 flex-shrink-0">
                  {qa.score >= 6
                    ? <CheckCircle2 size={18} className="text-emerald-400" />
                    : <XCircle size={18} className="text-red-400" />}
                  <span className={clsx('font-bold text-sm',
                    qa.score >= 7 ? 'text-emerald-400' : qa.score >= 5 ? 'text-amber-400' : 'text-red-400')}>
                    {qa.score?.toFixed(1)}/10
                  </span>
                </div>
              </div>

              <div className="space-y-2">
                <div className="p-3 bg-slate-800/50 rounded-lg">
                  <p className="text-xs font-medium text-slate-500 mb-1">Your Answer</p>
                  <p className="text-sm text-slate-300">{qa.userAnswer}</p>
                </div>
                {qa.aiEvaluation && (
                  <div className="p-3 bg-brand-500/5 border border-brand-500/20 rounded-lg">
                    <p className="text-xs font-medium text-brand-400 mb-1">AI Evaluation</p>
                    <p className="text-sm text-slate-300">{qa.aiEvaluation}</p>
                  </div>
                )}
                {qa.idealAnswer && (
                  <div className="p-3 bg-emerald-500/5 border border-emerald-500/20 rounded-lg">
                    <p className="text-xs font-medium text-emerald-400 mb-1">Ideal Answer</p>
                    <p className="text-sm text-slate-300">{qa.idealAnswer}</p>
                  </div>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
