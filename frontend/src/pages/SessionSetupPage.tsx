import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { sessionApi } from '../services/api'
import toast from 'react-hot-toast'
import { Brain, Code2, Users, Briefcase, Cpu } from 'lucide-react'
import clsx from 'clsx'

const TOPICS = [
  'Java Core', 'Spring Boot', 'Data Structures', 'System Design',
  'SQL & Databases', 'REST APIs', 'Microservices', 'OOP Concepts',
  'React.js', 'Node.js', 'Docker & Kubernetes', 'Problem Solving',
]

const SESSION_TYPES = [
  { value: 'technical', label: 'Technical', icon: Code2, desc: 'Coding, concepts & architecture' },
  { value: 'behavioral', label: 'Behavioral', icon: Users, desc: 'STAR-format past experiences' },
  { value: 'hr', label: 'HR Round', icon: Briefcase, desc: 'Culture fit & career goals' },
  { value: 'mixed', label: 'Mixed', icon: Cpu, desc: 'Combination of all types' },
]

const DIFFICULTIES = ['easy', 'medium', 'hard']

export default function SessionSetupPage() {
  const [form, setForm] = useState({
    topic: '', difficulty: 'medium', sessionType: 'technical', totalQuestions: 10
  })
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  const handleStart = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!form.topic) return toast.error('Please select or enter a topic')
    setLoading(true)
    try {
      const res = await sessionApi.start(form)
      const question = res.data
      // Navigate to interview page with session data in state
      navigate(`/interview/${question.sessionId || 'new'}`, {
        state: { question, sessionSetup: form }
      })
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Failed to start session')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-2xl mx-auto fade-in">
      <div className="mb-8">
        <h1 className="text-2xl font-bold text-white">New Interview Session</h1>
        <p className="text-slate-400 mt-1">Configure your personalised AI interview</p>
      </div>

      <form onSubmit={handleStart} className="space-y-6">
        {/* Topic */}
        <div className="card p-6">
          <h2 className="font-semibold text-white mb-4 flex items-center gap-2">
            <Brain size={18} className="text-brand-400" /> Topic
          </h2>
          <div className="flex flex-wrap gap-2 mb-3">
            {TOPICS.map(t => (
              <button key={t} type="button"
                onClick={() => setForm(p => ({ ...p, topic: t }))}
                className={clsx(
                  'px-3 py-1.5 rounded-lg text-sm font-medium transition-all border',
                  form.topic === t
                    ? 'bg-brand-500 border-brand-500 text-white'
                    : 'border-slate-700 text-slate-400 hover:border-brand-500 hover:text-brand-400'
                )}>
                {t}
              </button>
            ))}
          </div>
          <input className="input mt-2" placeholder="Or type a custom topic…"
            value={TOPICS.includes(form.topic) ? '' : form.topic}
            onChange={e => setForm(p => ({ ...p, topic: e.target.value }))} />
        </div>

        {/* Session Type */}
        <div className="card p-6">
          <h2 className="font-semibold text-white mb-4">Interview Type</h2>
          <div className="grid grid-cols-2 gap-3">
            {SESSION_TYPES.map(({ value, label, icon: Icon, desc }) => (
              <button key={value} type="button"
                onClick={() => setForm(p => ({ ...p, sessionType: value }))}
                className={clsx(
                  'flex items-start gap-3 p-4 rounded-xl border text-left transition-all',
                  form.sessionType === value
                    ? 'border-brand-500 bg-brand-500/10'
                    : 'border-slate-700 hover:border-slate-600 bg-slate-800/30'
                )}>
                <Icon size={20} className={form.sessionType === value ? 'text-brand-400 mt-0.5' : 'text-slate-500 mt-0.5'} />
                <div>
                  <p className={clsx('font-medium text-sm', form.sessionType === value ? 'text-white' : 'text-slate-300')}>
                    {label}
                  </p>
                  <p className="text-xs text-slate-500 mt-0.5">{desc}</p>
                </div>
              </button>
            ))}
          </div>
        </div>

        {/* Difficulty + Question Count */}
        <div className="card p-6">
          <div className="grid grid-cols-2 gap-6">
            <div>
              <h2 className="font-semibold text-white mb-3">Difficulty</h2>
              <div className="flex gap-2">
                {DIFFICULTIES.map(d => (
                  <button key={d} type="button"
                    onClick={() => setForm(p => ({ ...p, difficulty: d }))}
                    className={clsx(
                      'flex-1 py-2 rounded-lg text-sm font-medium border capitalize transition-all',
                      form.difficulty === d
                        ? d === 'easy' ? 'bg-emerald-500/20 border-emerald-500 text-emerald-400'
                          : d === 'medium' ? 'bg-amber-500/20 border-amber-500 text-amber-400'
                          : 'bg-red-500/20 border-red-500 text-red-400'
                        : 'border-slate-700 text-slate-400 hover:border-slate-500'
                    )}>
                    {d}
                  </button>
                ))}
              </div>
            </div>
            <div>
              <h2 className="font-semibold text-white mb-3">Questions</h2>
              <select className="input"
                value={form.totalQuestions}
                onChange={e => setForm(p => ({ ...p, totalQuestions: Number(e.target.value) }))}>
                {[5, 10, 15, 20].map(n => (
                  <option key={n} value={n}>{n} questions</option>
                ))}
              </select>
            </div>
          </div>
        </div>

        <button type="submit" className="btn-primary w-full py-3 text-base" disabled={loading}>
          {loading ? (
            <span className="flex items-center justify-center gap-2">
              <div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
              Setting up session…
            </span>
          ) : 'Start Interview →'}
        </button>
      </form>
    </div>
  )
}
