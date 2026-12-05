import { useState } from 'react'
import { screenApi } from '../../api/axiosInstance'

const EMPTY = { name: '', totalRows: '', totalColumns: '', defaultPrice: '' }

export default function ManageScreens() {
  const [form, setForm] = useState(EMPTY)
  const [submitting, setSubmitting] = useState(false)
  const [msg, setMsg] = useState({ text: '', type: '' })
  const [created, setCreated] = useState([])

  const setField = (key, val) => setForm((f) => ({ ...f, [key]: val }))

  const handleSubmit = async (e) => {
    e.preventDefault()
    setSubmitting(true)
    setMsg({ text: '', type: '' })
    try {
      const { data } = await screenApi.create({
        name: form.name,
        totalRows: parseInt(form.totalRows, 10),
        totalColumns: parseInt(form.totalColumns, 10),
        defaultPrice: parseFloat(form.defaultPrice),
      })
      setMsg({ text: `Screen "${data.name}" created with ${data.seatLayout?.length} seats.`, type: 'success' })
      setCreated((prev) => [data, ...prev])
      setForm(EMPTY)
    } catch (err) {
      setMsg({ text: err.response?.data?.message || 'Failed to create screen.', type: 'error' })
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="grid lg:grid-cols-2 gap-8">
      <div>
        <h2 className="font-semibold text-lg mb-4">Create Screen</h2>
        {msg.text && (
          <div className={`text-sm rounded-lg px-4 py-3 mb-4 ${
            msg.type === 'success'
              ? 'bg-green-900/40 border border-green-700 text-green-300'
              : 'bg-red-900/40 border border-red-700 text-red-300'
          }`}>{msg.text}</div>
        )}
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm text-gray-400 mb-1">Screen Name</label>
            <input type="text" required className="input-field" placeholder="e.g. Screen 1"
              value={form.name} onChange={(e) => setField('name', e.target.value)} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm text-gray-400 mb-1">Total Rows</label>
              <input type="number" required min="1" max="30" className="input-field" placeholder="10"
                value={form.totalRows} onChange={(e) => setField('totalRows', e.target.value)} />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">Total Columns</label>
              <input type="number" required min="1" max="50" className="input-field" placeholder="12"
                value={form.totalColumns} onChange={(e) => setField('totalColumns', e.target.value)} />
            </div>
          </div>
          <div>
            <label className="block text-sm text-gray-400 mb-1">Default Seat Price (₹)</label>
            <input type="number" required min="0" step="0.01" className="input-field" placeholder="250"
              value={form.defaultPrice} onChange={(e) => setField('defaultPrice', e.target.value)} />
          </div>

          {form.totalRows && form.totalColumns && (
            <p className="text-xs text-gray-500">
              This will auto-generate <strong className="text-amber-400">{form.totalRows * form.totalColumns}</strong> seats
              ({form.totalRows} rows × {form.totalColumns} cols).
            </p>
          )}

          <button type="submit" disabled={submitting} className="btn-primary w-full">
            {submitting ? 'Creating...' : 'Create Screen'}
          </button>
        </form>
      </div>

      <div>
        <h2 className="font-semibold text-lg mb-4">Recently Created</h2>
        {created.length === 0 ? (
          <div className="card text-center py-8 text-gray-500 text-sm">
            Create a screen to see it here.
          </div>
        ) : (
          <div className="space-y-3">
            {created.map((s) => (
              <div key={s.id} className="card">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="font-medium">{s.name}</p>
                    <p className="text-xs text-gray-500">{s.seatLayout?.length} seats total</p>
                  </div>
                  <span className="text-xs text-gray-600 font-mono">{s.id?.slice(0, 8)}…</span>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
