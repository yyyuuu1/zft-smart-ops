import request from '@/utils/request'

// 工单统计接口
export const getWorkOrderStatistics = (data) => request.post('/manage/dashboard/getWorkOrderStatistics', data)

// 销售统计接口
export const getSalesStatistics = (data) => request.post('/manage/dashboard/getSalesStatistics', data)

// 商品热榜前10统计
export const getHotProductRankings = (data) => request.post('/manage/dashboard/getHotProductRankings', data)

// 合作商点位数Top5统计
export const getPartnerNodeTopFive = () => request.post('/manage/dashboard/getPartnerNodeTopFive')

// 异常设备监控统计
export const getFaultyEquipment = () => request.post('/manage/dashboard/getFaultyEquipment')

// 销售额趋势
export const getSalesAmountTrend = (data) => request.post('/manage/dashboard/getSalesAmountTrend', data)

// 销售额分布（按区域）
export const getSalesAmountByRegion = (data) => request.post('/manage/dashboard/getSalesAmountByRegion', data)
