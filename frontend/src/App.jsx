import { Routes, Route } from 'react-router-dom'
import Navbar from './components/Navbar'
import ProtectedRoute from './components/ProtectedRoute'
import AdminRoute from './components/AdminRoute'

import Home from './pages/Home'
import Login from './pages/Login'
import Signup from './pages/Signup'
import MovieDetail from './pages/MovieDetail'
import SeatSelection from './pages/SeatSelection'
import MyBookings from './pages/MyBookings'
import BookingConfirmation from './pages/BookingConfirmation'

import AdminLayout from './pages/admin/AdminLayout'
import ManageMovies from './pages/admin/ManageMovies'
import ManageScreens from './pages/admin/ManageScreens'
import ManageShows from './pages/admin/ManageShows'

export default function App() {
  return (
    <div className="flex flex-col min-h-screen">
      <Navbar />
      <main className="flex-1">
        <Routes>
          {/* Public */}
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/signup" element={<Signup />} />
          <Route path="/movies/:id" element={<MovieDetail />} />

          {/* Protected — any authenticated user */}
          <Route element={<ProtectedRoute />}>
            <Route path="/shows/:showId/seats" element={<SeatSelection />} />
            <Route path="/bookings" element={<MyBookings />} />
            <Route path="/booking-confirmation/:bookingId" element={<BookingConfirmation />} />
          </Route>

          {/* Protected — ADMIN role only */}
          <Route element={<AdminRoute />}>
            <Route path="/admin" element={<AdminLayout />}>
              <Route path="movies" element={<ManageMovies />} />
              <Route path="screens" element={<ManageScreens />} />
              <Route path="shows" element={<ManageShows />} />
            </Route>
          </Route>
        </Routes>
      </main>

      <footer className="border-t border-gray-800 py-6 text-center text-gray-500 text-sm">
        © {new Date().getFullYear()} MyShow. All rights reserved.
      </footer>
    </div>
  )
}
