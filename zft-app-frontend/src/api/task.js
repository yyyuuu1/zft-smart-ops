import request from './base'

export const getTaskList = (params) => {
  const transformedParams = {
    pageNum: params.page,
    pageSize: params.pageSize,
    innerCode: params.innerCode || undefined,
    taskCode: params.taskCode || undefined,
    status: params.status === '' ? undefined : params.status,
    userId: params.userId || undefined
  }
  return request.get('/api/app/task/list', { params: transformedParams })
}

export const acceptTask = (taskId, userId) => {
  return request.post(`/api/app/task/accept/${taskId}`, null, { params: { userId } })
}

export const rejectTask = (taskId, desc, userId) => {
  return request.post(`/api/app/task/cancel/${taskId}`, { desc }, { params: { userId } })
}

export const completeTask = (taskId, userId) => {
  return request.post(`/api/app/task/complete/${taskId}`, null, { params: { userId } })
}

export const getTaskDetail = (taskId) => {
  return request.get(`/api/app/task/detail/${taskId}`)
}
