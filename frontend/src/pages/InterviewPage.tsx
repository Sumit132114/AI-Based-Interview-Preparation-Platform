import React, { useState, useEffect, useRef } from 'react'
import { useParams, useLocation, useNavigate } from 'react-router-dom'
import { sessionApi, QuestionResponse, AnswerEvaluation } from '../services/api'
import toast from 'react-hot-toast'
import { CheckCircle2, XCircle, Send, ChevronRight, Trophy } from 'lucide-react'
import clsx from 'clsx'

type Phase = 'question' | 'evaluation' | 'complete'

export default function InterviewPage() {
  const { sessionId } = useParams<{ sessionId: string }>()
  const location = useLocation()
  const navigate = useNavigate()
  const state = location.state as { question: QuestionResponse & { sessionId: number }; sessionSetup: any }

  const [currentQuestion, setCurrentQuestion] = useState<QuestionResponse | null>(
    state?.question || null
  )
  const [sessionIdNum, setSessionIdNum] = useState<number>(
    state?.question?.sessionId || Number(sessionId)
  )
  const [answer, setAnswer] = useState('')
  const [evaluation, setEvaluation] = useState<AnswerEvaluation | null>(null)
  const [phase, setPhase] = useState<Phase>('question')
  const [loading, setLoading] = useState(false)
  const [answeredCount, setAnsweredCount] = useState(0)
  const textareaRef = useRef<HTMLTextAreaElement>(null)

  useEffect(() => {
    if (!state?.question) {
      toast.error('No session data found')
      navigate('/sessions/new')
    }
  }, [])

  const submitAnswer = async () => {
    if (!answer.trim()) return toast.error('Please provide an answer')
    setLoading(true)
    try {
      const res = await sessionApi.submitAnswer(sessionIdNum, { answer })
      const eval_: AnswerEvaluation = res.data
      setEvaluation(eval_)
      setAnsweredCount(c => c + 1)
      setPhase(eval_.sessionComplete ? 'complete' : 'evaluation')
    } catch (err: any) {
      toast.error('Failed to submit answer')
    } finally {
      setLoading(false)
    }
  }

  const nextQuestion = () => {
    if (evaluation?.nextQuestion) {
      setCurrentQuestion(prev => prev ? {
        ...prev,
        questionNumber: prev.questionNumber + 1,
        question: evaluation.nextQuestion!,
        isLastQuestion: (prev.questionNumber + 1) >= (prev.totalQuestions)
      } : null)
      setAnswer('')
      setEvaluation(null)
      setPhase('question')
      setTimeout(() => textareaRef.current?.focus(), 100)
    }
  }

  const totalQ = currentQuestion?.totalQuestions || 10
  const progress = (answeredCount / totalQ) * 100

  if (!currentQuestion) return null

  return (
    <div className="min-h-screen bg-slate-950 flex flex-col">
      {/* Top bar */}
      <div className="border-b border-slate-800 bg-slate-900/60 px-6 py-3">
        <div className="max-w-3xl mx-auto flex items-center justify-between">
          <div>
            <span className="text-sm font-medium text-white">{currentQuestion.topic}</span>
            <span className="text-slate-500 text-sm mx-2">·</span>
            <span className="text-sm text-slate-400 capitalize">{currentQuestion.difficulty}</span>
          </div>
          <div className="flex items-center gap-3">
            <span className="text-sm text-slate-400">
              {answeredCount}/{totalQ} answered
            </span>
            <div className="w-24 h-1.5 bg-slate-700 rounded-full overflow-hidden">
              <div className="h-full bg-brand-500 rounded-full transition-all duration-500"
                style={{ width: `${progress}%` }} />
            </div>
          </div>
        </div>
      </div>

      <div className="flex-1 flex items-start justify-center p-6 pt-8">
        <div className="w-full max-w-3xl fade-in">

          {/* Completed screen */}
          {phase === 'complete' && (
            <div className="card p-10 text-center">
              <div className="w-20 h-20 bg-emerald-500/20 rounded-full flex items-center justify-center mx-auto mb-5">
                <Trophy size={36} className="text-emerald-400" />
              </div>
              <h2 className="text-2xl font-bold text-white mb-2">Session Complete!</h2>
              <p className="text-slate-400 mb-2">You've answered all {totalQ} questions.</p>
              {evaluation && (
                <div className="mt-4 p-4 bg-slate-800/50 rounded-xl text-left mb-6">
                  <p className="text-sm text-slate-400 font-medium mb-1">Last answer feedback:</p>
                  <p className="text-sm text-slate-200">{evaluation.aiEvaluation}</p>
                </div>
              )}
              <button onClick={() => navigate('/dashboard')} className="btn-primary px-8 py-3">
                Back to Dashboard
              </button>
              <button onClick={() => navigate(`/sessions/${sessionIdNum}`)}
                className="btn-ghost ml-3 px-8 py-3">
                View Full Report
              </button>
            </div>
          )}

          {/* Question card */}
          {phase !== 'complete' && (
            <>
              <div className="card p-6 mb-4">
                <div className="flex items-center justify-between mb-4">
                  <span className="text-xs font-semibold text-brand-400 uppercase tracking-wider">
                    Question {answeredCount + 1} of {totalQ}
                  </span>
                  {currentQuestion.isLastQuestion && (
                    <span className="badge bg-amber-500/20 text-amber-400">Final Question</span>
                  )}
                </div>
                <p className="text-lg text-white leading-relaxed font-medium">
                  {currentQuestion.question}
                </p>
              </div>

              {/* Answer area */}
              {phase === 'question' && (
                <div className="card p-6">
                  <label className="label">Your Answer</label>
                  <textarea ref={textareaRef}
                    className="input min-h-[160px] resize-none mb-4 font-mono text-sm"
                    placeholder="Type your answer here… Take your time, think through your response."
                    value={answer}
                    onChange={e => setAnswer(e.target.value)}
                    onKeyDown={e => {
                      if (e.key === 'Enter' && e.ctrlKey) submitAnswer()
                    }} />
                  <div className="flex items-center justify-between">
                    <p className="text-xs text-slate-500">Ctrl+Enter to submit</p>
                    <button onClick={submitAnswer} disabled={loading}
                      className="btn-primary flex items-center gap-2">
                      {loading ? (
                        <div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
                      ) : <Send size={16} />}
                      {loading ? 'Evaluating…' : 'Submit Answer'}
                    </button>
                  </div>
                </div>
              )}

              {/* Evaluation */}
              {phase === 'evaluation' && evaluation && (
                <div className="space-y-4 fade-in">
                  {/* Score */}
                  <div className="card p-5 flex items-center gap-4">
                    <div className={clsx(
                      'w-14 h-14 rounded-full flex items-center justify-center text-xl font-bold flex-shrink-0',
                      evaluation.score >= 7 ? 'bg-emerald-500/20 text-emerald-400'
                        : evaluation.score >= 5 ? 'bg-amber-500/20 text-amber-400'
                        : 'bg-red-500/20 text-red-400'
                    )}>
                      {evaluation.score.toFixed(1)}
                    </div>
                    <div>
                      <p className="font-semibold text-white">
                        {evaluation.score >= 7 ? 'Great answer!' : evaluation.score >= 5 ? 'Good attempt' : 'Needs improvement'}
                      </p>
                      <p className="text-sm text-slate-400 mt-0.5">{evaluation.aiEvaluation}</p>
                    </div>
                    {evaluation.score >= 6
                      ? <CheckCircle2 size={22} className="text-emerald-400 ml-auto flex-shrink-0" />
                      : <XCircle size={22} className="text-red-400 ml-auto flex-shrink-0" />}
                  </div>

                  {/* Ideal Answer */}
                  <div className="card p-5">
                    <p className="text-sm font-semibold text-slate-300 mb-2">Ideal Answer</p>
                    <p className="text-sm text-slate-400 leading-relaxed">{evaluation.idealAnswer}</p>
                  </div>

                  {/* Tags */}
                  {evaluation.tags?.length > 0 && (
                    <div className="flex gap-2 flex-wrap">
                      {evaluation.tags.map(tag => (
                        <span key={tag} className="badge bg-brand-500/20 text-brand-400">{tag}</span>
                      ))}
                    </div>
                  )}

                  {!evaluation.sessionComplete && (
                    <button onClick={nextQuestion} className="btn-primary w-full flex items-center justify-center gap-2 py-3">
                      Next Question <ChevronRight size={18} />
                    </button>
                  )}
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  )
}
