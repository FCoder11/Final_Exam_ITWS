import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api'
})

export const tankApi = {
  getAll: () => api.get('/tanks'),
  create: (data) => api.post('/tanks', data),
  update: (id, data) => api.put(`/tanks/${id}`, data),
  delete: (id) => api.delete(`/tanks/${id}`)
}

export const fishApi = {
  getAll: () => api.get('/fish'),
  create: (data) => api.post('/fish', data),
  update: (id, data) => api.put(`/fish/${id}`, data),
  delete: (id) => api.delete(`/fish/${id}`)
}

export const coralApi = {
  getAll: () => api.get('/corals'),
  create: (data) => api.post('/corals', data),
  update: (id, data) => api.put(`/corals/${id}`, data),
  delete: (id) => api.delete(`/corals/${id}`)
}
