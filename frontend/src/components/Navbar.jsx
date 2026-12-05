import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useState } from 'react'

export default function Navbar() {
  const { user, isAuthenticated, isAdmin, logout } = useAuth()
  const navigate = useNavigate()
  const [menuOpen, setMenuOpen] = useState(false)

  const handleLogout = async () => {
    await logout()
    navigate('/login')
  }

  return (
    <nav className="sticky top-0 z-50 bg-gray-950/95 backdrop-blur border-b border-gray-800">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">
          <Link to="/" className="flex items-center gap-2">
            <span className="text-2xl">🎬</span>
            <span className="text-xl font-bold text-amber-500">MyShow</span>
          </Link>

          <div className="hidden md:flex items-center gap-6">
            <Link to="/" className="text-gray-300 hover:text-amber-400 transition-colors">Movies</Link>
            {isAuthenticated && (
              <Link to="/bookings" className="text-gray-300 hover:text-amber-400 transition-colors">My Bookings</Link>
            )}
            {isAdmin && (
              <div className="relative group">
                <button className="text-gray-300 hover:text-amber-400 transition-colors flex items-center gap-1">
                  Admin ▾
                </button>
                <div className="absolute right-0 mt-2 w-44 bg-gray-800 border border-gray-700 rounded-lg shadow-xl opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none group-hover:pointer-events-auto">
                  <Link to="/admin/movies"  className="block px-4 py-2.5 hover:bg-gray-700 rounded-t-lg">🎬 Movies</Link>
                  <Link to="/admin/screens" className="block px-4 py-2.5 hover:bg-gray-700">🏟️ Screens</Link>
                  <Link to="/admin/shows"   className="block px-4 py-2.5 hover:bg-gray-700 rounded-b-lg">📅 Shows</Link>
                </div>
              </div>
            )}
          </div>

          <div className="hidden md:flex items-center gap-3">
            {isAuthenticated ? (
              <div className="flex items-center gap-3">
                <span className="text-gray-400 text-sm">👋 {user?.name}</span>
                <button onClick={handleLogout} className="btn-secondary text-sm py-1.5">Logout</button>
              </div>
            ) : (
              <>
                <Link to="/login"  className="btn-secondary text-sm py-1.5">Login</Link>
                <Link to="/signup" className="btn-primary  text-sm py-1.5">Sign Up</Link>
              </>
            )}
          </div>

          <button onClick={() => setMenuOpen(!menuOpen)} className="md:hidden text-gray-300 hover:text-white">
            <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              {menuOpen
                ? <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                : <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 12h16M4 18h16" />}
            </svg>
          </button>
        </div>
      </div>

      {menuOpen && (
        <div className="md:hidden border-t border-gray-800 bg-gray-950 px-4 pb-4 pt-2 flex flex-col gap-3">
          <Link to="/" onClick={() => setMenuOpen(false)} className="text-gray-300 hover:text-amber-400 py-1">Movies</Link>
          {isAuthenticated && (
            <Link to="/bookings" onClick={() => setMenuOpen(false)} className="text-gray-300 hover:text-amber-400 py-1">My Bookings</Link>
          )}
          {isAdmin && (
            <>
              <Link to="/admin/movies"  onClick={() => setMenuOpen(false)} className="text-gray-300 hover:text-amber-400 py-1">Admin: Movies</Link>
              <Link to="/admin/screens" onClick={() => setMenuOpen(false)} className="text-gray-300 hover:text-amber-400 py-1">Admin: Screens</Link>
              <Link to="/admin/shows"   onClick={() => setMenuOpen(false)} className="text-gray-300 hover:text-amber-400 py-1">Admin: Shows</Link>
            </>
          )}
          <hr className="border-gray-800" />
          {isAuthenticated ? (
            <button onClick={handleLogout} className="btn-secondary text-sm text-left">Logout</button>
          ) : (
            <div className="flex gap-3">
              <Link to="/login"  onClick={() => setMenuOpen(false)} className="btn-secondary text-sm">Login</Link>
              <Link to="/signup" onClick={() => setMenuOpen(false)} className="btn-primary  text-sm">Sign Up</Link>
            </div>
          )}
        </div>
      )}
    </nav>
  )
}
