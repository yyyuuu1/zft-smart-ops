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
