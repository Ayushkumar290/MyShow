const STATUS_STYLES = {
  AVAILABLE: 'bg-gray-700 hover:bg-green-600 cursor-pointer border-gray-600',
  SELECTED:  'bg-amber-500 border-amber-400 cursor-pointer text-gray-950 font-bold',
  LOCKED:    'bg-yellow-700/60 border-yellow-600 cursor-not-allowed opacity-70',
  BOOKED:    'bg-red-900/60 border-red-800 cursor-not-allowed opacity-60',
  BLOCKED:   'bg-gray-800 border-gray-700 cursor-not-allowed opacity-40',
}

const TYPE_LABEL = { REGULAR: 'Regular', PREMIUM: 'Premium', VIP: 'VIP' }

export default function SeatGrid({ seats, selected, onToggle }) {
  if (!seats?.length) return <p className="text-gray-500">No seats available.</p>

  const rows = seats.reduce((acc, seat) => {
    if (!acc[seat.row]) acc[seat.row] = []
    acc[seat.row].push(seat)
    return acc
  }, {})

  const seatStatus = (seat) => {
    if (selected.includes(seat.seatNumber)) return 'SELECTED'
    return seat.status
  }

  return (
    <div className="space-y-3">
      <div className="flex flex-wrap gap-4 text-xs text-gray-400 mb-4">
        {[
          { label: 'Available', cls: 'bg-gray-700 border-gray-600' },
          { label: 'Selected',  cls: 'bg-amber-500 border-amber-400' },
          { label: 'Booked',    cls: 'bg-red-900/60 border-red-800 opacity-60' },
          { label: 'Locked',    cls: 'bg-yellow-700/60 border-yellow-600 opacity-70' },
          { label: 'Blocked',   cls: 'bg-gray-800 border-gray-700 opacity-40' },
        ].map(({ label, cls }) => (
          <span key={label} className="flex items-center gap-1.5">
            <span className={`w-4 h-4 rounded border ${cls} inline-block`} />
            {label}
          </span>
        ))}
      </div>

      <div className="relative text-center mb-6">
        <div className="h-1.5 bg-gradient-to-r from-transparent via-amber-400 to-transparent rounded-full mb-1" />
        <span className="text-gray-500 text-xs tracking-widest uppercase">Screen</span>
      </div>

      {Object.entries(rows)
        .sort(([a], [b]) => a.localeCompare(b))
        .map(([row, rowSeats]) => (
          <div key={row} className="flex items-center gap-2">
            <span className="w-6 text-center text-gray-500 text-sm font-mono shrink-0">{row}</span>
            <div className="flex flex-wrap gap-1.5">
              {rowSeats
                .sort((a, b) => a.number - b.number)
                .map((seat) => {
                  const status = seatStatus(seat)
                  return (
                    <button
                      key={seat.seatNumber}
                      title={`${seat.seatNumber} · ${TYPE_LABEL[seat.type] ?? seat.type} · ₹${seat.price}`}
                      disabled={['BOOKED', 'LOCKED', 'BLOCKED'].includes(status)}
                      onClick={() => onToggle(seat)}
                      className={`w-8 h-8 text-xs rounded border font-mono transition-all ${STATUS_STYLES[status]}`}
                    >
                      {seat.number}
                    </button>
                  )
                })}
            </div>
          </div>
        ))}
    </div>
  )
}
