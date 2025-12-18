import request from '@/utils/request'

// 工单统计接口
export const getWorkOrderStatistics = (data) => request.post('/manage/dashboard/getWorkOrderStatistics', data)

// 销售统计接口
export const getSalesStatistics = (data) => request.post('/manage/dashboard/getSalesStatistics', data)

// 商品热榜前10统计
export const getHotProductRankings = (data) => request.post('/manage/dashboard/getHotProductRankings', data)
