import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import Spinner from './Spinner'

export default function AdminRoute() {
  const { isAuthenticated, isAdmin, loading } = useAuth()

  if (loading) return <Spinner size="lg" className="mt-32" />
  if (!isAuthenticated) return <Navigate to="/login" replace />
  if (!isAdmin) return (
    <div className="max-w-lg mx-auto mt-32 text-center">
      <div className="text-6xl mb-4">🚫</div>
      <h1 className="text-2xl font-bold text-red-400 mb-2">Access Denied</h1>
      <p className="text-gray-400">You need ADMIN privileges to view this page.</p>
    </div>
  )
  return <Outlet />
}
