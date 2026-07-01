import request from '@/utils/request'

export const pageDrivers = params => request.get('/drivers/page', { params })
export const listDrivers = () => request.get('/drivers/all')
export const getDriver = id => request.get(`/drivers/${id}`)
export const createDriver = data => request.post('/drivers', data)
export const updateDriver = (id, data) => request.put(`/drivers/${id}`, data)
export const deleteDriver = id => request.delete(`/drivers/${id}`)
