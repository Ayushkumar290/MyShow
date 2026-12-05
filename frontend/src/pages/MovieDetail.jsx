import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { movieApi, showApi } from '../api/axiosInstance'
import Spinner from '../components/Spinner'

function formatDateTime(iso) {
  return new Date(iso).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })
}

function availableCount(seats) {
  return seats?.filter((s) => s.status === 'AVAILABLE').length ?? 0
}

export default function MovieDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [movie, setMovie]   = useState(null)
  const [shows, setShows]   = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError]   = useState('')

  useEffect(() => {
    setLoading(true)
    Promise.all([movieApi.getById(id), showApi.getByMovie(id)])
      .then(([movieRes, showRes]) => {
        setMovie(movieRes.data)
        setShows(showRes.data)
      })
      .catch(() => setError('Failed to load movie details.'))
      .finally(() => setLoading(false))
  }, [id])

  if (loading) return <Spinner size="lg" className="mt-32" />
  if (error)   return <div className="text-center mt-32 text-red-400">{error}</div>
  if (!movie)  return null

  return (
    <div className="max-w-6xl mx-auto px-4 py-10">
      <div className="flex flex-col md:flex-row gap-8 mb-12">
        <img
          src={movie.posterUrl}
          alt={movie.title}
          className="w-56 h-80 object-cover rounded-xl shrink-0 self-start border border-gray-800 shadow-2xl"
          onError={(e) => { e.target.src = 'https://placehold.co/224x320/1f2937/9ca3af?text=No+Poster' }}
        />
        <div className="flex-1">
          <h1 className="text-3xl md:text-4xl font-extrabold text-white mb-3">{movie.title}</h1>
          <div className="flex flex-wrap gap-2 mb-4">
            <span className="badge bg-amber-500/20 text-amber-400">{movie.genre}</span>
            <span className="badge bg-gray-800 text-gray-300">{movie.language}</span>
            <span className="badge bg-gray-800 text-gray-300">⭐ {movie.rating}</span>
            <span className="badge bg-gray-800 text-gray-300">🕐 {movie.durationMinutes} min</span>
          </div>
          <p className="text-gray-400 leading-relaxed mb-4">{movie.description}</p>
          <p className="text-gray-500 text-sm">
            Release Date: <span className="text-gray-300">{movie.releaseDate}</span>
          </p>
        </div>
      </div>

      <h2 className="text-xl font-bold mb-4 text-white">📅 Available Shows</h2>
      {shows.length === 0 ? (
        <div className="card text-center py-10 text-gray-500">
          <div className="text-4xl mb-2">🎭</div>
          <p>No shows scheduled for this movie yet.</p>
        </div>
      ) : (
        <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {shows.map((show) => {
            const avail = availableCount(show.seats)
            return (
              <div key={show.id} className="card hover:border-amber-500/40 transition-all">
                <p className="text-sm text-gray-300 font-medium mb-0.5">🕐 {formatDateTime(show.startTime)}</p>
                <p className="text-xs text-gray-500 mb-3">Ends {formatDateTime(show.endTime)}</p>
                <div className="flex items-center justify-between">
                  <span className={`text-sm font-medium ${avail > 0 ? 'text-green-400' : 'text-red-400'}`}>
                    {avail > 0 ? `${avail} seats left` : '🔴 Housefull'}
                  </span>
                  <button
                    onClick={() => navigate(`/shows/${show.id}/seats`, { state: { movie, show } })}
                    disabled={avail === 0}
                    className="btn-primary text-sm py-1.5 px-4"
                  >
                    Book Now
                  </button>
                </div>
              </div>
            )
          })}
        </div>
      )}
    </div>
  )
}
