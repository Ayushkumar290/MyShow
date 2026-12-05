import { useEffect, useState } from 'react'
import { movieApi } from '../api/axiosInstance'
import MovieCard from '../components/MovieCard'
import Spinner from '../components/Spinner'

export default function Home() {
  const [movies, setMovies] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [genre, setGenre] = useState('All')

  useEffect(() => {
    movieApi.getAll()
      .then(({ data }) => setMovies(data))
      .catch(() => setError('Failed to load movies. Is the backend running?'))
      .finally(() => setLoading(false))
  }, [])

  const genres = ['All', ...new Set(movies.map((m) => m.genre).filter(Boolean))]

  const filtered = movies.filter((m) => {
    const matchesSearch = m.title.toLowerCase().includes(search.toLowerCase())
    const matchesGenre  = genre === 'All' || m.genre === genre
    return matchesSearch && matchesGenre
  })

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      <div className="text-center mb-10">
        <h1 className="text-4xl md:text-5xl font-extrabold text-white mb-3">
          🎬 Book Your <span className="text-amber-500">Show</span>
        </h1>
        <p className="text-gray-400 text-lg">Find the latest movies and book seats instantly.</p>
      </div>

      <div className="flex flex-col sm:flex-row gap-3 mb-8">
        <input
          type="text"
          placeholder="Search movies..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="input-field sm:max-w-xs"
        />
        <div className="flex gap-2 flex-wrap">
          {genres.map((g) => (
            <button
              key={g}
              onClick={() => setGenre(g)}
              className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                genre === g
                  ? 'bg-amber-500 text-gray-950'
                  : 'bg-gray-800 text-gray-300 hover:bg-gray-700'
              }`}
            >
              {g}
            </button>
          ))}
        </div>
      </div>

      {loading && <Spinner size="lg" className="mt-16" />}
      {error && (
        <div className="text-center py-16 text-red-400">
          <div className="text-5xl mb-3">⚠️</div>
          <p>{error}</p>
        </div>
      )}
      {!loading && !error && filtered.length === 0 && (
        <div className="text-center py-16 text-gray-500">
          <div className="text-5xl mb-3">🎭</div>
          <p>No movies found.</p>
        </div>
      )}
      {!loading && !error && filtered.length > 0 && (
        <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-5">
          {filtered.map((movie) => <MovieCard key={movie.id} movie={movie} />)}
        </div>
      )}
    </div>
  )
}
