import request from '@/utils/request'

// 工单统计接口
export const getWorkOrderStatistics = (data) => request.post('/manage/dashboard/getWorkOrderStatistics', data)

// 销售统计接口
export const getSalesStatistics = (data) => request.post('/manage/dashboard/getSalesStatistics', data)
