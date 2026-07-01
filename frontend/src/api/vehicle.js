import request from '@/utils/request'

export const pageVehicles = params => request.get('/vehicles/page', { params })
export const listVehicles = () => request.get('/vehicles/all')
export const getVehicle = id => request.get(`/vehicles/${id}`)
export const createVehicle = data => request.post('/vehicles', data)
export const updateVehicle = (id, data) => request.put(`/vehicles/${id}`, data)
export const deleteVehicle = id => request.delete(`/vehicles/${id}`)
