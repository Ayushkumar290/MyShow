import axios from 'axios'

let _accessToken = null
let _refreshing = null

export const setAccessToken = (token) => { _accessToken = token }
export const getAccessToken = () => _accessToken

const api = axios.create({
  baseURL: '/api',
  withCredentials: true,
})

api.interceptors.request.use((config) => {
  if (_accessToken) {
    config.headers.Authorization = `Bearer ${_accessToken}`
  }
  return config
})

api.interceptors.response.use(
  (res) => res,
  async (err) => {
    const original = err.config

    if (
      err.response?.status === 401 &&
      !original._retry &&
      !original.url?.includes('/users/login') &&
      !original.url?.includes('/users/signup') &&
      !original.url?.includes('/users/refresh')
    ) {
      original._retry = true

      if (!_refreshing) {
        _refreshing = api
          .post('/users/refresh')
          .then((r) => {
            const newToken = r.data.accessToken
            setAccessToken(newToken)
            return newToken
          })
          .catch(() => {
            setAccessToken(null)
            return null
          })
          .finally(() => { _refreshing = null })
      }

      const newToken = await _refreshing
      if (newToken) {
        original.headers.Authorization = `Bearer ${newToken}`
        return api(original)
      }
    }

    return Promise.reject(err)
  },
)

export const authApi = {
  signup:    (data) => api.post('/users/signup', data),
  login:     (data) => api.post('/users/login', data),
  refresh:   ()     => api.post('/users/refresh'),
  logout:    ()     => api.post('/users/logout'),
  logoutAll: ()     => api.post('/users/logout-all'),
  me:        ()     => api.get('/users/me'),
}

export const movieApi = {
  getAll:  ()           => api.get('/movies'),
  getById: (id)         => api.get(`/movies/${id}`),
  create:  (data)       => api.post('/admin/movies', data),
  update:  (id, data)   => api.put(`/admin/movies/${id}`, data),
  delete:  (id)         => api.delete(`/admin/delete/${id}`),
}

export const showApi = {
  getAll:     ()           => api.get('/show'),
  getById:    (id)         => api.get(`/show/${id}`),
  getByMovie: (movieId)    => api.get(`/show/movie/${movieId}`),
  create:     (data)       => api.post('/show', data),
  update:     (id, data)   => api.put(`/show/${id}`, data),
  delete:     (id)         => api.delete(`/show/${id}`),
}

export const screenApi = {
  create: (data)       => api.post('/screen', data),
  update: (id, data)   => api.put(`/screen/${id}`, data),
  delete: (id)         => api.delete(`/screen/${id}`),
}

export const bookingApi = {
  getMyBookings: ()           => api.get('/bookings/me'),
  getById:       (id)         => api.get(`/bookings/${id}`),
  create:        (data)       => api.post('/bookings/create', data),
  confirm:       (data)       => api.post('/bookings/confirm', data),
  cancel:        (bookingId)  => api.put(`/bookings/cancel/${bookingId}`),
}

export default api
