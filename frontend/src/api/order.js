import request from '@/utils/request'

export const pageOrders = params => request.get('/orders/page', { params })
export const getOrder = id => request.get(`/orders/${id}`)
export const getTracking = id => request.get(`/orders/${id}/tracking`)
export const createOrder = data => request.post('/orders', data)
export const updateOrder = (id, data) => request.put(`/orders/${id}`, data)
export const deleteOrder = id => request.delete(`/orders/${id}`)
export const updateOrderStatus = (id, data) => request.patch(`/orders/${id}/status`, data)
