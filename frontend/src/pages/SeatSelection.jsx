import { useEffect, useState, useCallback } from 'react'
import { useParams, useLocation, useNavigate } from 'react-router-dom'
import { showApi, bookingApi } from '../api/axiosInstance'
import SeatGrid from '../components/SeatGrid'
import Spinner from '../components/Spinner'

const RAZORPAY_KEY = import.meta.env.VITE_RAZORPAY_KEY_ID || 'rzp_test_placeholder'

function loadRazorpayScript() {
  return new Promise((resolve) => {
    if (window.Razorpay) return resolve(true)
    const script = document.createElement('script')
    script.src = 'https://checkout.razorpay.com/v1/checkout.js'
    script.onload  = () => resolve(true)
    script.onerror = () => resolve(false)
    document.body.appendChild(script)
  })
}

export default function SeatSelection() {
  const { showId }   = useParams()
  const location     = useLocation()
  const navigate     = useNavigate()

  const [show, setShow]           = useState(location.state?.show || null)
  const [movie, setMovie]         = useState(location.state?.movie || null)
  const [selected, setSelected]   = useState([])
  const [selSeats, setSelSeats]   = useState([])
  const [loading, setLoading]     = useState(!show)
  const [paying, setPaying]       = useState(false)
  const [error, setError]         = useState('')

  const refreshShow = useCallback(() => {
    setLoading(true)
    showApi.getById(showId)
      .then(({ data }) => setShow(data))
      .catch(() => setError('Failed to load show.'))
      .finally(() => setLoading(false))
  }, [showId])

  useEffect(() => { if (!show) refreshShow() }, [show, refreshShow])

  const toggleSeat = (seat) => {
    if (['BOOKED', 'LOCKED', 'BLOCKED'].includes(seat.status)) return
    setSelected((prev) =>
      prev.includes(seat.seatNumber)
        ? prev.filter((s) => s !== seat.seatNumber)
        : [...prev, seat.seatNumber]
    )
    setSelSeats((prev) =>
      prev.find((s) => s.seatNumber === seat.seatNumber)
        ? prev.filter((s) => s.seatNumber !== seat.seatNumber)
        : [...prev, seat]
    )
  }

  const totalAmount = selSeats.reduce((sum, s) => sum + s.price, 0)

  const handlePay = async () => {
    if (selected.length === 0) return
    setError('')
    setPaying(true)
    try {
      const loaded = await loadRazorpayScript()
      if (!loaded) throw new Error('Razorpay failed to load. Check your internet connection.')

      const { data: order } = await bookingApi.create({ showId, seatNumbers: selected })

      await new Promise((resolve, reject) => {
        const rzp = new window.Razorpay({
          key:         RAZORPAY_KEY,
          amount:      order.amount * 100,
          currency:    order.currency,
          order_id:    order.razorpayOrderId,
          name:        'MyShow',
          description: movie?.title || 'Movie Ticket',
          theme:       { color: '#f59e0b' },
          handler: async (response) => {
            try {
              await bookingApi.confirm({
                razorpayOrderId:    response.razorpay_order_id,
                razorpayPaymentId:  response.razorpay_payment_id,
                razorpaySignature:  response.razorpay_signature,
                bookingId:          order.bookingId,
              })
              navigate(`/booking-confirmation/${order.bookingId}`)
              resolve()
            } catch (e) {
              reject(e)
            }
          },
          modal: {
            ondismiss: async () => {
              await bookingApi.cancel(order.bookingId).catch(() => {})
              reject(new Error('Payment cancelled.'))
            },
          },
        })
        rzp.on('payment.failed', (resp) => reject(new Error(resp.error.description)))
        rzp.open()
      })
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Payment failed. Please try again.')
      refreshShow()
    } finally {
      setPaying(false)
    }
  }

  if (loading) return <Spinner size="lg" className="mt-32" />

  return (
    <div className="max-w-6xl mx-auto px-4 py-8">
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-white">{movie?.title ?? 'Select Seats'}</h1>
        {show && (
          <p className="text-gray-400 text-sm mt-1">
            🕐 {new Date(show.startTime).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })}
          </p>
        )}
      </div>

      {error && (
        <div className="bg-red-900/40 border border-red-700 text-red-300 rounded-lg px-4 py-3 mb-5 text-sm">
          {error}
        </div>
      )}

      <div className="grid lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 card overflow-x-auto">
          <SeatGrid seats={show?.seats ?? []} selected={selected} onToggle={toggleSeat} />
        </div>

        <div className="space-y-4">
          <div className="card">
            <h3 className="font-semibold mb-3">Booking Summary</h3>
            {selected.length === 0 ? (
              <p className="text-gray-500 text-sm">Select at least one seat to continue.</p>
            ) : (
              <>
                <ul className="space-y-1.5 mb-4 max-h-48 overflow-y-auto">
                  {selSeats.map((s) => (
                    <li key={s.seatNumber} className="flex justify-between text-sm">
                      <span className="text-gray-300">
                        {s.seatNumber}
                        <span className="text-gray-500 ml-1 text-xs">({s.type})</span>
                      </span>
                      <span className="text-amber-400 font-medium">₹{s.price}</span>
                    </li>
                  ))}
                </ul>
                <div className="border-t border-gray-800 pt-3 flex justify-between font-bold">
                  <span>Total</span>
                  <span className="text-amber-400 text-lg">₹{totalAmount}</span>
                </div>
              </>
            )}
          </div>

          <button
            onClick={handlePay}
            disabled={selected.length === 0 || paying}
            className="btn-primary w-full text-base"
          >
            {paying ? 'Processing...' : `Pay ₹${totalAmount}`}
          </button>

          <button onClick={refreshShow} className="btn-secondary w-full text-sm">
            🔄 Refresh Seats
          </button>
        </div>
      </div>
    </div>
  )
}
