import { useEffect, useState } from 'react'
import { movieApi } from '../../api/axiosInstance'
import Spinner from '../../components/Spinner'

const EMPTY = {
  title: '', description: '', genre: '', durationMinutes: '',
  language: '', rating: '', releaseDate: '', posterUrl: '',
}

export default function ManageMovies() {
  const [movies, setMovies]       = useState([])
  const [loading, setLoading]     = useState(true)
  const [form, setForm]           = useState(EMPTY)
  const [editId, setEditId]       = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const [msg, setMsg]             = useState({ text: '', type: '' })

  const fetchMovies = () => {
    movieApi.getAll()
      .then(({ data }) => setMovies(data))
      .catch(() => setMsg({ text: 'Failed to load movies.', type: 'error' }))
      .finally(() => setLoading(false))
  }
  useEffect(() => { fetchMovies() }, [])

  const setField = (key, val) => setForm((f) => ({ ...f, [key]: val }))

  const startEdit = (movie) => {
    setEditId(movie.id)
    setForm({
      title:           movie.title,
      description:     movie.description,
      genre:           movie.genre,
      durationMinutes: movie.durationMinutes,
      language:        movie.language,
      rating:          movie.rating,
      releaseDate:     movie.releaseDate ?? '',
      posterUrl:       movie.posterUrl,
    })
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const resetForm = () => { setForm(EMPTY); setEditId(null); setMsg({ text: '', type: '' }) }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setSubmitting(true)
    setMsg({ text: '', type: '' })
    try {
      const payload = { ...form, durationMinutes: parseInt(form.durationMinutes, 10) }
      if (editId) {
        await movieApi.update(editId, payload)
        setMsg({ text: 'Movie updated successfully.', type: 'success' })
      } else {
        await movieApi.create(payload)
        setMsg({ text: 'Movie added successfully.', type: 'success' })
      }
      resetForm()
      fetchMovies()
    } catch (err) {
      setMsg({ text: err.response?.data?.message || 'Operation failed.', type: 'error' })
    } finally {
      setSubmitting(false)
    }
  }

  const handleDelete = async (id) => {
    if (!confirm('Delete this movie? This cannot be undone.')) return
    try {
      await movieApi.delete(id)
      fetchMovies()
    } catch {
      setMsg({ text: 'Delete failed.', type: 'error' })
    }
  }

  const msgClass = msg.type === 'success'
    ? 'bg-green-900/40 border-green-700 text-green-300'
    : 'bg-red-900/40 border-red-700 text-red-300'

  return (
    <div className="grid lg:grid-cols-5 gap-8">
      <div className="lg:col-span-2">
        <h2 className="font-semibold text-lg mb-4">{editId ? 'Edit Movie' : 'Add Movie'}</h2>

        {msg.text && (
          <div className={`text-sm border rounded-lg px-4 py-3 mb-4 ${msgClass}`}>{msg.text}</div>
        )}

        <form onSubmit={handleSubmit} className="space-y-3">
          {[
            ['title',           'Title',                'text'],
            ['genre',           'Genre',                'text'],
            ['language',        'Language',             'text'],
            ['rating',          'Rating (e.g. PG-13)',  'text'],
            ['durationMinutes', 'Duration (minutes)',   'number'],
            ['releaseDate',     'Release Date',         'date'],
            ['posterUrl',       'Poster URL',           'url'],
          ].map(([key, label, type]) => (
            <div key={key}>
              <label className="block text-sm text-gray-400 mb-1">{label}</label>
              <input
                type={type} required className="input-field"
                value={form[key]}
                onChange={(e) => setField(key, e.target.value)}
              />
            </div>
          ))}
          <div>
            <label className="block text-sm text-gray-400 mb-1">Description</label>
            <textarea
              required rows={3} className="input-field resize-none"
              value={form.description}
              onChange={(e) => setField('description', e.target.value)}
            />
          </div>
          <div className="flex gap-3 pt-1">
            <button type="submit" disabled={submitting} className="btn-primary flex-1">
              {submitting ? 'Saving...' : editId ? 'Update Movie' : 'Add Movie'}
            </button>
            {editId && (
              <button type="button" onClick={resetForm} className="btn-secondary">Cancel</button>
            )}
          </div>
        </form>
      </div>

      <div className="lg:col-span-3">
        <h2 className="font-semibold text-lg mb-4">All Movies ({movies.length})</h2>
        {loading ? <Spinner /> : (
          <div className="space-y-3 max-h-[75vh] overflow-y-auto pr-1">
            {movies.map((m) => (
              <div key={m.id} className="card flex items-center gap-4">
                <img
                  src={m.posterUrl} alt={m.title}
                  className="w-10 h-14 object-cover rounded shrink-0"
                  onError={(e) => { e.target.src = 'https://placehold.co/40x56/1f2937/9ca3af?text=?' }}
                />
                <div className="flex-1 min-w-0">
                  <p className="font-medium truncate">{m.title}</p>
                  <p className="text-gray-500 text-xs">{m.genre} · {m.language} · {m.durationMinutes} min</p>
                </div>
                <div className="flex gap-2 shrink-0">
                  <button onClick={() => startEdit(m)}    className="btn-secondary text-xs py-1 px-3">Edit</button>
                  <button onClick={() => handleDelete(m.id)} className="btn-danger text-xs py-1 px-3">Del</button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
