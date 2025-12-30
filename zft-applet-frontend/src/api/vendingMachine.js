import request from '@/utils/request'

// 获取所有售货机编号
export const getVendingMachineList = () => request.get('/vm/list')

// 根据售货机编号获取商品列表
export const getSkuListByInnerCode = (innerCode) => request.get(`/vm/skuList/${innerCode}`)
