import api from './index'
export const getAddresses = () => api.get('/address/list')
export const addAddress = data => api.post('/address', data)
export const updateAddress = (id, data) => api.put('/address/' + id, data)
export const deleteAddress = id => api.delete('/address/' + id)
export const setDefault = id => api.put('/address/' + id + '/default')
