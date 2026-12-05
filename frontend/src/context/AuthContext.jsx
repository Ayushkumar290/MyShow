import { createContext, useContext, useEffect, useState, useCallback } from 'react'
import { authApi, setAccessToken, getAccessToken } from '../api/axiosInstance'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  const fetchUser = useCallback(async () => {
    try {
      const { data } = await authApi.me()
      setUser(data)
    } catch {
      setUser(null)
    }
  }, [])

  useEffect(() => {
    const rehydrate = async () => {
      try {
        const { data } = await authApi.refresh()
        setAccessToken(data.accessToken)
        await fetchUser()
      } catch {
        setAccessToken(null)
        setUser(null)
      } finally {
        setLoading(false)
      }
    }
    rehydrate()
  }, [fetchUser])

  const login = async (email, password) => {
    const { data } = await authApi.login({ email, password })
    setAccessToken(data.accessToken)
    await fetchUser()
    return data
  }

  const signup = async (name, email, password) => {
    const { data } = await authApi.signup({ name, email, password })
    setAccessToken(data.accessToken)
    await fetchUser()
    return data
  }

  const logout = async () => {
    try { await authApi.logout() } catch { /* ignore */ }
    setAccessToken(null)
    setUser(null)
  }

  const isAdmin = user?.role?.includes('ADMIN') ?? false
  const isAuthenticated = !!getAccessToken() && !!user

  return (
    <AuthContext.Provider value={{ user, loading, isAuthenticated, isAdmin, login, signup, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
