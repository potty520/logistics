import request from '@/utils/request'

export const pageWarehouses = params => request.get('/warehouses/page', { params })
export const listWarehouses = () => request.get('/warehouses/all')
export const getWarehouse = id => request.get(`/warehouses/${id}`)
export const createWarehouse = data => request.post('/warehouses', data)
export const updateWarehouse = (id, data) => request.put(`/warehouses/${id}`, data)
export const deleteWarehouse = id => request.delete(`/warehouses/${id}`)
