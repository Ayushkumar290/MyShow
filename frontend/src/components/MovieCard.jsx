import { Link } from 'react-router-dom'

export default function MovieCard({ movie }) {
  return (
    <Link to={`/movies/${movie.id}`} className="group block">
      <div className="bg-gray-900 border border-gray-800 rounded-xl overflow-hidden hover:border-amber-500/50 transition-all hover:shadow-xl hover:shadow-amber-500/10 hover:-translate-y-1 duration-200">
        <div className="aspect-[2/3] overflow-hidden bg-gray-800">
          <img
            src={movie.posterUrl || 'https://placehold.co/300x450/1f2937/9ca3af?text=No+Poster'}
            alt={movie.title}
            className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
            onError={(e) => { e.target.src = 'https://placehold.co/300x450/1f2937/9ca3af?text=No+Poster' }}
          />
        </div>
        <div className="p-4">
          <h3 className="font-semibold text-gray-100 truncate group-hover:text-amber-400 transition-colors">
            {movie.title}
          </h3>
          <div className="flex items-center gap-1.5 mt-1.5 flex-wrap">
            <span className="badge bg-amber-500/20 text-amber-400">{movie.genre}</span>
            <span className="badge bg-gray-800 text-gray-400">{movie.language}</span>
            <span className="badge bg-gray-800 text-gray-400">⭐ {movie.rating}</span>
          </div>
          <p className="text-gray-500 text-xs mt-2">{movie.durationMinutes} min</p>
        </div>
      </div>
    </Link>
  )
}
