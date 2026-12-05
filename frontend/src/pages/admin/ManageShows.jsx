import { useEffect, useState } from 'react'
import { showApi, movieApi } from '../../api/axiosInstance'
import Spinner from '../../components/Spinner'

const EMPTY = { movieId: '', screenId: '', startTime: '', endTime: '' }

export default function ManageShows() {
  const [shows, setShows] = useState([])
  const [movies, setMovies] = useState([])
  const [loading, setLoading] = useState(true)
  const [form, setForm] = useState(EMPTY)
  const [submitting, setSubmitting] = useState(false)
  const [msg, setMsg] = useState({ text: '', type: '' })

  const fetchAll = () => {
    Promise.all([showApi.getAll(), movieApi.getAll()])
      .then(([showRes, movieRes]) => {
        setShows(showRes.data)
        setMovies(movieRes.data)
      })
      .catch(() => setMsg({ text: 'Failed to load data.', type: 'error' }))
      .finally(() => setLoading(false))
  }
  useEffect(() => { fetchAll() }, [])

  const setField = (key, val) => setForm((f) => ({ ...f, [key]: val }))

  const handleSubmit = async (e) => {
    e.preventDefault()
    setSubmitting(true)
    setMsg({ text: '', type: '' })
    try {
      await showApi.create({
        movieId: form.movieId,
        screenId: form.screenId,
        startTime: new Date(form.startTime).toISOString(),
        endTime: new Date(form.endTime).toISOString(),
      })
      setMsg({ text: 'Show scheduled successfully.', type: 'success' })
      setForm(EMPTY)
      fetchAll()
    } catch (err) {
      setMsg({ text: err.response?.data?.message || 'Failed to create show.', type: 'error' })
    } finally {
      setSubmitting(false)
    }
  }

  const handleDelete = async (id) => {
    if (!confirm('Delete this show?')) return
    try {
      await showApi.delete(id)
      fetchAll()
    } catch {
      setMsg({ text: 'Delete failed.', type: 'error' })
    }
  }

  const getMovieTitle = (movieId) => movies.find((m) => m.id === movieId)?.title ?? movieId

  return (
    <div className="grid lg:grid-cols-5 gap-8">
      <div className="lg:col-span-2">
        <h2 className="font-semibold text-lg mb-4">Schedule Show</h2>
        {msg.text && (
          <div className={`text-sm rounded-lg px-4 py-3 mb-4 ${
            msg.type === 'success'
              ? 'bg-green-900/40 border border-green-700 text-green-300'
              : 'bg-red-900/40 border border-red-700 text-red-300'
          }`}>{msg.text}</div>
        )}
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm text-gray-400 mb-1">Movie</label>
            <select required className="input-field"
              value={form.movieId} onChange={(e) => setField('movieId', e.target.value)}>
              <option value="">Select a movie…</option>
              {movies.map((m) => <option key={m.id} value={m.id}>{m.title}</option>)}
            </select>
          </div>
          <div>
            <label className="block text-sm text-gray-400 mb-1">Screen ID</label>
            <input type="text" required className="input-field" placeholder="Paste the Screen ID"
              value={form.screenId} onChange={(e) => setField('screenId', e.target.value)} />
            <p className="text-xs text-gray-600 mt-1">Create a screen first and copy its ID.</p>
          </div>
          <div>
            <label className="block text-sm text-gray-400 mb-1">Start Time</label>
            <input type="datetime-local" required className="input-field"
              value={form.startTime} onChange={(e) => setField('startTime', e.target.value)} />
          </div>
          <div>
            <label className="block text-sm text-gray-400 mb-1">End Time</label>
            <input type="datetime-local" required className="input-field"
              value={form.endTime} onChange={(e) => setField('endTime', e.target.value)} />
          </div>
          <button type="submit" disabled={submitting} className="btn-primary w-full">
            {submitting ? 'Scheduling...' : 'Schedule Show'}
          </button>
        </form>
      </div>

      <div className="lg:col-span-3">
        <h2 className="font-semibold text-lg mb-4">All Shows ({shows.length})</h2>
        {loading ? <Spinner /> : (
          <div className="space-y-3 max-h-[70vh] overflow-y-auto pr-1">
            {shows.length === 0 && (
              <div className="card text-center py-8 text-gray-500 text-sm">No shows yet.</div>
            )}
            {shows.map((s) => (
              <div key={s.id} className="card flex items-center justify-between gap-4">
                <div className="min-w-0">
                  <p className="font-medium truncate">{getMovieTitle(s.movieId)}</p>
                  <p className="text-xs text-gray-500">
                    {new Date(s.startTime).toLocaleString('en-IN', { dateStyle: 'short', timeStyle: 'short' })}
                    {' → '}
                    {new Date(s.endTime).toLocaleString('en-IN', { timeStyle: 'short' })}
                  </p>
                  <p className="text-xs text-gray-600 font-mono mt-0.5">{s.id?.slice(0, 12)}…</p>
                </div>
                <button onClick={() => handleDelete(s.id)} className="btn-danger text-xs py-1 px-3 shrink-0">
                  Del
                </button>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
