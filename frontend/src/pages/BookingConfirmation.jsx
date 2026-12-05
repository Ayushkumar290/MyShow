import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { bookingApi } from '../api/axiosInstance'
import Spinner from '../components/Spinner'

const STATUS_CONFIG = {
  CONFIRMED:       { icon: '✅', color: 'text-green-400',  label: 'Confirmed' },
  PENDING_PAYMENT: { icon: '⏳', color: 'text-yellow-400', label: 'Pending Payment' },
  FAILED:          { icon: '❌', color: 'text-red-400',    label: 'Failed' },
  CANCELLED:       { icon: '🚫', color: 'text-gray-400',   label: 'Cancelled' },
}

function Row({ label, value, mono = false }) {
  return (
    <div className="flex justify-between gap-4 text-sm border-b border-gray-800 pb-2 last:border-0">
      <span className="text-gray-400 shrink-0">{label}</span>
      <span className={`text-right text-gray-100 ${mono ? 'font-mono text-xs break-all' : ''}`}>{value}</span>
    </div>
  )
}

export default function BookingConfirmation() {
  const { bookingId }         = useParams()
  const [booking, setBooking] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError]     = useState('')

  useEffect(() => {
    bookingApi.getById(bookingId)
      .then(({ data }) => setBooking(data))
      .catch(() => setError('Could not fetch booking details.'))
      .finally(() => setLoading(false))
  }, [bookingId])

  if (loading) return <Spinner size="lg" className="mt-32" />

  const cfg = STATUS_CONFIG[booking?.status] ?? STATUS_CONFIG.FAILED

  return (
    <div className="max-w-lg mx-auto px-4 py-16 text-center">
      <div className="text-7xl mb-4">{cfg.icon}</div>
      <h1 className={`text-3xl font-bold mb-2 ${cfg.color}`}>Booking {cfg.label}</h1>

      {error ? (
        <p className="text-red-400 mt-4">{error}</p>
      ) : booking ? (
        <div className="card text-left mt-8 space-y-3">
          <Row label="Booking ID"  value={booking.id} mono />
          <Row label="Seats"       value={booking.seatNumbers?.join(', ')} />
          <Row label="Status"      value={<span className={`font-medium ${cfg.color}`}>{cfg.label}</span>} />
          <Row label="Booked At"   value={new Date(booking.bookingTime).toLocaleString('en-IN')} />
        </div>
      ) : null}

      <div className="flex gap-3 justify-center mt-8">
        <Link to="/bookings" className="btn-secondary">My Bookings</Link>
        <Link to="/"         className="btn-primary">Browse Movies</Link>
      </div>
    </div>
  )
}
