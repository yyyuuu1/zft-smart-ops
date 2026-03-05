import request from './base'

export const getEmpList = (params) => request.post('/api/app/emp/list', params)
