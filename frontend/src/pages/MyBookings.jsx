import { useEffect, useState } from 'react'
import { bookingApi } from '../api/axiosInstance'
import { Link } from 'react-router-dom'
import Spinner from '../components/Spinner'

const STATUS_BADGE = {
  CONFIRMED:       'bg-green-500/20 text-green-400',
  PENDING_PAYMENT: 'bg-yellow-500/20 text-yellow-400',
  FAILED:          'bg-red-500/20 text-red-400',
  CANCELLED:       'bg-gray-500/20 text-gray-400',
}

export default function MyBookings() {
  const [bookings, setBookings]   = useState([])
  const [loading, setLoading]     = useState(true)
  const [error, setError]         = useState('')
  const [cancelling, setCancelling] = useState(null)

  const fetchBookings = () => {
    setLoading(true)
    bookingApi.getMyBookings()
      .then(({ data }) =>
        setBookings(data.sort((a, b) => new Date(b.bookingTime) - new Date(a.bookingTime)))
      )
      .catch(() => setError('Could not load bookings.'))
      .finally(() => setLoading(false))
  }

  useEffect(() => { fetchBookings() }, [])

  const handleCancel = async (bookingId) => {
    if (!confirm('Are you sure you want to cancel this booking?')) return
    setCancelling(bookingId)
    try {
      await bookingApi.cancel(bookingId)
      fetchBookings()
    } catch {
      alert('Cancellation failed. Please try again.')
    } finally {
      setCancelling(null)
    }
  }

  if (loading) return <Spinner size="lg" className="mt-32" />

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      <h1 className="text-2xl font-bold mb-6">🎟️ My Bookings</h1>

      {error && <p className="text-red-400 mb-4">{error}</p>}

      {!loading && bookings.length === 0 ? (
        <div className="card text-center py-16 text-gray-500">
          <div className="text-5xl mb-3">🎭</div>
          <p className="mb-4">No bookings yet.</p>
          <Link to="/" className="btn-primary">Browse Movies</Link>
        </div>
      ) : (
        <div className="space-y-4">
          {bookings.map((b) => (
            <div key={b.id} className="card flex flex-col sm:flex-row sm:items-center gap-4">
              <div className="flex-1 space-y-1 min-w-0">
                <div className="flex items-center gap-2 flex-wrap">
                  <span className={`badge ${STATUS_BADGE[b.status] ?? 'bg-gray-800 text-gray-400'}`}>
                    {b.status?.replace('_', ' ')}
                  </span>
                  <span className="text-gray-500 text-xs">
                    {new Date(b.bookingTime).toLocaleString('en-IN', { dateStyle: 'short', timeStyle: 'short' })}
                  </span>
                </div>
                <p className="text-sm text-gray-300">
                  <span className="text-gray-500">Seats: </span>
                  {b.seatNumbers?.join(', ')}
                </p>
                <p className="text-xs text-gray-600 font-mono truncate">{b.id}</p>
              </div>
              <div className="flex gap-2 shrink-0">
                <Link to={`/booking-confirmation/${b.id}`} className="btn-secondary text-sm py-1.5">
                  View
                </Link>
                {b.status === 'CONFIRMED' && (
                  <button
                    onClick={() => handleCancel(b.id)}
                    disabled={cancelling === b.id}
                    className="btn-danger text-sm py-1.5"
                  >
                    {cancelling === b.id ? '...' : 'Cancel'}
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
