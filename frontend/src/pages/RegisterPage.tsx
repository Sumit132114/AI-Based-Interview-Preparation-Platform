import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { authApi } from '../services/api'
import toast from 'react-hot-toast'
import { Brain } from 'lucide-react'

export default function RegisterPage() {
  const [form, setForm] = useState({
    username: '', email: '', password: '', fullName: '',
    targetRole: '', experienceLevel: 'fresher', techStack: ''
  })
  const [loading, setLoading] = useState(false)
  const { login } = useAuth()
  const navigate = useNavigate()

  const set = (k: string) => (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) =>
    setForm(p => ({ ...p, [k]: e.target.value }))

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setLoading(true)
    try {
      const res = await authApi.register(form)
      const { accessToken, user } = res.data
      login(accessToken, user)
      toast.success('Account created! Let\'s start practising.')
      navigate('/dashboard')
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Registration failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center p-4 py-10">
      <div className="w-full max-w-lg fade-in">
        <div className="flex items-center justify-center gap-3 mb-8">
          <div className="w-10 h-10 bg-brand-500 rounded-xl flex items-center justify-center">
            <Brain size={22} className="text-white" />
          </div>
          <span className="text-2xl font-bold text-white">InterviewAI</span>
        </div>

        <div className="card p-8">
          <h1 className="text-xl font-semibold text-white mb-1">Create account</h1>
          <p className="text-slate-400 text-sm mb-6">Start your AI-powered interview preparation</p>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="label">Full Name</label>
                <input className="input" placeholder="John Doe" value={form.fullName} onChange={set('fullName')} />
              </div>
              <div>
                <label className="label">Username *</label>
                <input className="input" placeholder="johndoe" value={form.username} onChange={set('username')} required />
              </div>
            </div>
            <div>
              <label className="label">Email *</label>
              <input className="input" type="email" placeholder="john@example.com" value={form.email} onChange={set('email')} required />
            </div>
            <div>
              <label className="label">Password *</label>
              <input className="input" type="password" placeholder="Min. 6 characters" value={form.password} onChange={set('password')} required minLength={6} />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="label">Experience Level</label>
                <select className="input" value={form.experienceLevel} onChange={set('experienceLevel')}>
                  <option value="fresher">Fresher</option>
                  <option value="mid">Mid-level (2-5 yrs)</option>
                  <option value="senior">Senior (5+ yrs)</option>
                </select>
              </div>
              <div>
                <label className="label">Target Role</label>
                <input className="input" placeholder="Backend Engineer" value={form.targetRole} onChange={set('targetRole')} />
              </div>
            </div>
            <div>
              <label className="label">Tech Stack</label>
              <input className="input" placeholder="Java, Spring Boot, SQL, Docker" value={form.techStack} onChange={set('techStack')} />
            </div>
            <button type="submit" className="btn-primary w-full mt-2" disabled={loading}>
              {loading ? 'Creating account…' : 'Create account'}
            </button>
          </form>

          <p className="mt-5 text-center text-sm text-slate-400">
            Already have an account?{' '}
            <Link to="/login" className="text-brand-400 hover:text-brand-300 font-medium">Sign in</Link>
          </p>
        </div>
      </div>
    </div>
  )
}
