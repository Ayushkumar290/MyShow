import { NavLink, Outlet } from 'react-router-dom'

const links = [
  { to: '/admin/movies',  label: '🎬 Movies'  },
  { to: '/admin/screens', label: '🏟️ Screens' },
  { to: '/admin/shows',   label: '📅 Shows'   },
]

export default function AdminLayout() {
  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      <h1 className="text-2xl font-bold mb-6 text-amber-500">⚙️ Admin Panel</h1>
      <div className="flex gap-2 mb-8 border-b border-gray-800 pb-4">
        {links.map(({ to, label }) => (
          <NavLink
            key={to} to={to}
            className={({ isActive }) =>
              `px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                isActive
                  ? 'bg-amber-500 text-gray-950'
                  : 'text-gray-400 hover:bg-gray-800 hover:text-gray-100'
              }`
            }
          >
            {label}
          </NavLink>
        ))}
      </div>
      <Outlet />
    </div>
  )
}
