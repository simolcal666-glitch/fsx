import api from './index'

export const getProductGroups = (productId, params) =>
  api.get('/group/product/' + productId, { params })

export const getGroupDetail = (id) =>
  api.get('/group/' + id)

export const createGroup = (data) =>
  api.post('/group/create', data)

export const joinGroup = (id, data) =>
  api.post('/group/' + id + '/join', data)

export const getMyGroupOrders = (params) =>
  api.get('/group/my', { params })
