<script setup>
import { getVendingMachineList, getSkuListByInnerCode } from '@/api/vendingMachine'
import { onMounted, ref, computed } from 'vue'
import { createOrder } from '@/api/order'
import AiAssistant from '@/components/AiAssistant.vue'

// 售货机列表
const vendingMachineList = ref([])
// 当前选中的售货机
const currentMachine = ref(null)
// 当前售货机的商品列表
const skuList = ref([])
// 加载状态
const loading = ref(true)
const searchTerm = ref('')
const animatingSkuId = ref(null)
const shakeSkuId = ref(null)
const ordering = ref(false)
const showToast = ref(false)
const toastMessage = ref('')
const showPayDialog = ref(false)
const selectedSku = ref(null)
const filteredMachineList = computed(() => {
  const q = searchTerm.value.trim().toLowerCase()
  if (!q) return vendingMachineList.value
  return vendingMachineList.value.filter(m => {
    const code = (m.innerCode || '').toLowerCase()
    const name = (m.name || '').toLowerCase()
    return code.includes(q) || name.includes(q)
  })
})

// 获取售货机列表
const fetchVendingMachines = async () => {
  try {
    // 后端返回的是一个List集合里面都是innerCode
    const res = await getVendingMachineList()

    // 将返回的innerCode列表转换为对象格式
    if (Array.isArray(res)) {
      vendingMachineList.value = res.map((innerCode, index) => ({
        innerCode: innerCode,
        name: `售货机 ${innerCode}` // 使用innerCode作为名称，或从后端获取更详细的信息
      }))
    } else if (res && Array.isArray(res.data)) {
      // 如果后端返回的是包装对象
      vendingMachineList.value = res.data.map((innerCode, index) => ({
        innerCode: innerCode,
        name: `售货机 ${innerCode}`
      }))
    }

    if (vendingMachineList.value.length > 0) {
      // 默认选择第一个售货机
      currentMachine.value = vendingMachineList.value[0]
      await fetchSkuList(currentMachine.value.innerCode)
    } else {
      // 如果没有获取到售货机列表，使用默认列表
      vendingMachineList.value = [
        { innerCode: 'VM001', name: '一号智能售货机' },
        { innerCode: 'VM002', name: '二号智能售货机' },
        { innerCode: 'VM003', name: '三号智能售货机' },
      ]
      currentMachine.value = vendingMachineList.value[0]
      await fetchSkuList(currentMachine.value.innerCode)
    }
  } catch (error) {
    console.error('获取售货机列表失败:', error)
    // 使用默认列表
    vendingMachineList.value = [
      { innerCode: 'VM001', name: '一号智能售货机' },
      { innerCode: 'VM002', name: '二号智能售货机' },
      { innerCode: 'VM003', name: '三号智能售货机' },
    ]

    if (vendingMachineList.value.length > 0) {
      currentMachine.value = vendingMachineList.value[0]
      await fetchSkuList(currentMachine.value.innerCode)
    }
  } finally {
    loading.value = false
  }
}

// 获取指定售货机的商品列表
const fetchSkuList = async (innerCode) => {
  try {
    // 另外一个接口就是要展示的数据，其中图片返回的是一个链接需要展示
    const res = await getSkuListByInnerCode(innerCode)
    skuList.value = res
  } catch (error) {
    console.error('获取商品列表失败:', error)
    // 如果请求失败，使用模拟数据
    skuList.value = [
      { skuId: 1, skuName: '可口可乐', price: 300, realPrice: 300, capacity: 10, image: '', unit: '330ml', discount: false },
      { skuId: 2, skuName: '百事可乐', price: 300, realPrice: 270, capacity: 8, image: '', unit: '330ml', discount: true },
      { skuId: 3, skuName: '矿泉水', price: 200, realPrice: 200, capacity: 15, image: '', unit: '550ml', discount: false },
      { skuId: 4, skuName: '橙汁', price: 400, realPrice: 400, capacity: 5, image: '', unit: '300ml', discount: false },
    ]
  }
}

// 切换售货机
const switchMachine = async (machine) => {
  currentMachine.value = machine
  loading.value = true
  await fetchSkuList(machine.innerCode)
  loading.value = false
}

const refreshSku = async () => {
  if (!currentMachine.value) return
  loading.value = true
  await fetchSkuList(currentMachine.value.innerCode)
  loading.value = false
}

const showToastMsg = (msg) => {
  toastMessage.value = msg
  showToast.value = true
  setTimeout(() => {
    showToast.value = false
  }, 2000)
}

const placeOrder = async (sku) => {
  if (ordering.value) return
  if (!currentMachine.value) return
  if ((sku.capacity || 0) <= 0) {
    shakeSkuId.value = sku.skuId
    showToastMsg('库存不足')
    setTimeout(() => {
      shakeSkuId.value = null
    }, 800)
    return
  }
  selectedSku.value = sku
  showPayDialog.value = true
}
const closePayDialog = () => {
  showPayDialog.value = false
  selectedSku.value = null
}
const payWechat = async () => {
  if (!selectedSku.value || !currentMachine.value) return
  try {
    ordering.value = true
    const payload = {
      innerCode: currentMachine.value.innerCode,
      skuId: selectedSku.value.skuId,
      openId: 'demo-open-id',
      payType: 2
    }
    await createOrder(payload)
    animatingSkuId.value = selectedSku.value.skuId
    selectedSku.value.capacity = Math.max(0, (selectedSku.value.capacity || 0) - 1)
    showToastMsg('下单成功')
    setTimeout(() => {
      animatingSkuId.value = null
    }, 1200)
  } catch (e) {
    const msg = e?.response?.data || '下单失败'
    showToastMsg(msg)
  } finally {
    ordering.value = false
    closePayDialog()
  }
}
const payAlipay = async () => {
  if (!selectedSku.value || !currentMachine.value) return
  try {
    ordering.value = true
    const payload = {
      innerCode: currentMachine.value.innerCode,
      skuId: selectedSku.value.skuId,
      openId: 'demo-open-id',
      payType: 1
    }
    await createOrder(payload)
    animatingSkuId.value = selectedSku.value.skuId
    selectedSku.value.capacity = Math.max(0, (selectedSku.value.capacity || 0) - 1)
    showToastMsg('下单成功')
    setTimeout(() => {
      animatingSkuId.value = null
    }, 1200)
  } catch (e) {
    const msg = e?.response?.data || '下单失败'
    showToastMsg(msg)
  } finally {
    ordering.value = false
    closePayDialog()
  }
}
const payBalance = async () => {
  if (!selectedSku.value || !currentMachine.value) return
  try {
    ordering.value = true
    const payload = {
      innerCode: currentMachine.value.innerCode,
      skuId: selectedSku.value.skuId,
      openId: 'demo-open-id',
      payType: 3
    }
    await createOrder(payload)
    animatingSkuId.value = selectedSku.value.skuId
    selectedSku.value.capacity = Math.max(0, (selectedSku.value.capacity || 0) - 1)
    showToastMsg('下单成功')
    setTimeout(() => {
      animatingSkuId.value = null
    }, 1200)
  } catch (e) {
    const msg = e?.response?.data || '下单失败'
    showToastMsg(msg)
  } finally {
    ordering.value = false
    closePayDialog()
  }
}
onMounted(() => {
  fetchVendingMachines()
})
</script>

<template>
  <div class="vending-machine-screen">
    <div v-if="showToast" class="toast">{{ toastMessage }}</div>
    <header class="header">
      <div class="brand">
        <span class="brand-logo">VM</span>
        <span class="brand-name">智能售货机屏幕</span>
      </div>
      <div class="brand-sub">让选择与展示更精致</div>
    </header>

    <div class="main-content">
      <!-- 左侧：商品展示区域 -->
      <div class="product-area">
        <div class="toolbar" v-if="currentMachine">
          <div class="machine-title">
            <span class="machine-pill">{{ currentMachine.innerCode }}</span>
            <span class="machine-name-strong">{{ currentMachine.name }}</span>
            <span class="item-count">共 {{ skuList.length }} 件商品</span>
          </div>
          <button class="refresh-button" @click="refreshSku">刷新</button>
        </div>

        <div v-if="loading" class="skeleton-grid">
          <div class="skeleton-card" v-for="n in 8" :key="n">
            <div class="skeleton-image"></div>
            <div class="skeleton-line"></div>
            <div class="skeleton-line short"></div>
          </div>
        </div>
        <div v-else-if="skuList.length === 0" class="empty-state">
          <div class="empty-icon">🛒</div>
          <div class="empty-title">暂无商品</div>
          <div class="empty-desc">请更换售货机或稍后再试</div>
        </div>
        <div v-else class="products-grid">
          <div v-for="sku in skuList" :key="sku.skuId" class="product-card"
            :class="{ 'discount': sku.discount, 'ordered': animatingSkuId === sku.skuId, 'shake': shakeSkuId === sku.skuId }">
            <div class="product-image">
              <img v-if="sku.image" :src="sku.image" :alt="sku.skuName"
                @error="(e) => { e.target.style.display = 'none'; e.target.nextElementSibling.style.display = 'flex'; }" />
              <div v-else class="image-placeholder">商品图片</div>
              <div class="image-overlay"></div>
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ sku.skuName }}</h3>
              <p class="product-unit">{{ sku.unit }}</p>
              <div class="price-section">
                <span class="price-chip">¥{{ (sku.realPrice / 100).toFixed(2) }}</span>
                <span v-if="sku.discount" class="original-price">¥{{ (sku.price / 100).toFixed(2) }}</span>
              </div>
              <div class="meta-row">
                <div class="capacity">库存 {{ sku.capacity }}</div>
              </div>
              <span v-if="sku.discount" class="discount-tag">折扣</span>
              <div class="actions">
                <button class="order-btn" :disabled="ordering" @click="placeOrder(sku)">
                  <span class="btn-glow"></span>
                  <span class="btn-label">下单</span>
                </button>
              </div>
            </div>
            <div v-if="animatingSkuId === sku.skuId" class="success-overlay">
              <div class="success-pulse">下单成功</div>
              <div class="confetti c1"></div>
              <div class="confetti c2"></div>
              <div class="confetti c3"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：售货机选择区域 -->
      <div class="machine-selector">
        <h2>选择售货机</h2>
        <div class="search-box">
          <input class="search-input" v-model="searchTerm" placeholder="输入编号或名称搜索" />
        </div>
        <ul class="machine-list">
          <li v-for="machine in filteredMachineList" :key="machine.innerCode"
            :class="{ 'active': currentMachine && currentMachine.innerCode === machine.innerCode }"
            @click="switchMachine(machine)">
            <span class="machine-code"><span class="status-dot"></span>{{ machine.innerCode }}</span>
            <span class="machine-name">{{ machine.name }}</span>
          </li>
        </ul>
      </div>
    </div>
  <div v-if="showPayDialog" class="pay-dialog-overlay">
    <div class="pay-dialog">
      <div class="pay-title">选择支付方式</div>
      <div class="pay-options">
        <button class="pay-btn wechat" @click="payWechat">微信支付</button>
        <button class="pay-btn alipay" @click="payAlipay">支付宝支付</button>
        <button class="pay-btn balance" @click="payBalance">余额支付</button>
      </div>
      <button class="pay-cancel" @click="closePayDialog">取消</button>
    </div>
  </div>
  <AiAssistant />
  </div>
</template>

<style scoped>
.vending-machine-screen {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: radial-gradient(1200px 600px at 10% 0%, #eef2ff 0%, #e3f2fd 30%, #f5f7fa 100%);
}

.header {
  background: transparent;
  color: #263238;
  padding: 1.2rem 1.6rem;
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

.brand {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.brand-logo {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #4f46e5, #06b6d4);
  color: #fff;
  font-weight: 700;
}

.brand-name {
  font-size: 1.3rem;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.brand-sub {
  color: #607d8b;
  font-size: 0.9rem;
}

.main-content {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.pay-dialog-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.pay-dialog {
  width: 360px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.18);
  padding: 20px;
}

.pay-title {
  font-weight: 700;
  font-size: 16px;
  margin-bottom: 12px;
  color: #263238;
}

.pay-options {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
}

.pay-btn {
  flex: 1;
  border: none;
  padding: 10px 12px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
}

.pay-btn.wechat {
  background: #09bb07;
  color: #fff;
}

.pay-btn.alipay {
  background: #1677ff;
  color: #fff;
}

.pay-btn.balance {
  background: #4caf50;
  color: #fff;
}

.pay-cancel {
  width: 100%;
  border: none;
  background: #eceff1;
  color: #455a64;
  padding: 10px 12px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
}

.product-area {
  flex: 1;
  padding: 1.2rem;
  overflow-y: auto;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 1rem;
}

.machine-title {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.machine-pill {
  display: inline-block;
  padding: 0.2rem 0.6rem;
  border-radius: 999px;
  background: #e8eaf6;
  color: #3949ab;
  font-weight: 600;
}

.machine-name-strong {
  font-weight: 700;
  color: #263238;
}

.item-count {
  color: #78909c;
  font-size: 0.9rem;
}

.refresh-button {
  appearance: none;
  border: none;
  background: linear-gradient(135deg, #4f46e5, #06b6d4);
  color: #fff;
  padding: 0.5rem 0.9rem;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
  box-shadow: 0 6px 12px rgba(79, 70, 229, 0.2);
}

.refresh-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 20px rgba(79, 70, 229, 0.25);
}

.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 1rem;
}

.skeleton-card {
  background: rgba(255, 255, 255, 0.7);
  border-radius: 12px;
  backdrop-filter: blur(8px);
  padding: 0.8rem;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}

.skeleton-image {
  height: 130px;
  border-radius: 8px;
  background: linear-gradient(90deg, #eceff1 25%, #f5f5f5 37%, #eceff1 63%);
  background-size: 400% 100%;
  animation: shimmer 1.4s ease-in-out infinite;
}

.skeleton-line {
  height: 14px;
  margin-top: 10px;
  border-radius: 6px;
  background: linear-gradient(90deg, #eceff1 25%, #f5f5f5 37%, #eceff1 63%);
  background-size: 400% 100%;
  animation: shimmer 1.4s ease-in-out infinite;
}

.skeleton-line.short {
  width: 60%;
}

@keyframes shimmer {
  0% {
    background-position: -200% 0;
  }

  100% {
    background-position: 200% 0;
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 2rem 1rem;
  color: #607d8b;
}

.empty-icon {
  font-size: 2rem;
  margin-bottom: 0.6rem;
}

.empty-title {
  font-weight: 700;
  color: #263238;
}

.empty-desc {
  font-size: 0.95rem;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 1rem;
}

.product-card {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 16px;
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.10);
  overflow: hidden;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
  position: relative;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 32px rgba(0, 0, 0, 0.16);
}

.product-image {
  height: 140px;
  background: #eceff1;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.image-placeholder {
  color: #7f8c8d;
  font-size: 0.8rem;
}

.image-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to bottom, rgba(0, 0, 0, 0) 40%, rgba(0, 0, 0, 0.08) 100%);
}

.product-info {
  padding: 1rem;
  position: relative;
}

.product-name {
  margin: 0 0 0.5rem 0;
  font-size: 1rem;
  font-weight: bold;
}

.product-unit {
  margin: 0 0 0.5rem 0;
  color: #7f8c8d;
  font-size: 0.8rem;
}

.price-section {
  display: flex;
  align-items: center;
  margin-bottom: 0.5rem;
  gap: 0.4rem;
}

.price-chip {
  display: inline-block;
  padding: 0.2rem 0.5rem;
  border-radius: 8px;
  background: #fff;
  color: #e74c3c;
  font-weight: 700;
  font-size: 1.05rem;
  box-shadow: 0 4px 12px rgba(231, 76, 60, 0.16);
}

.original-price {
  margin-left: 0.5rem;
  text-decoration: line-through;
  color: #95a5a6;
  font-size: 0.9rem;
}

.meta-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.capacity {
  font-size: 0.8rem;
  color: #27ae60;
}

.discount-tag {
  position: absolute;
  top: 0.6rem;
  right: 0.6rem;
  background: linear-gradient(135deg, #ff7043, #ffb74d);
  color: white;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  font-size: 0.7rem;
  font-weight: 700;
  box-shadow: 0 6px 12px rgba(255, 112, 67, 0.25);
}

.machine-selector {
  width: 250px;
  background: rgba(255, 255, 255, 0.9);
  border-left: 1px solid #ddd;
  padding: 1rem;
  overflow-y: auto;
  backdrop-filter: blur(10px);
}

.machine-selector h2 {
  margin-top: 0;
  margin-bottom: 1rem;
  text-align: center;
}

.search-box {
  margin-bottom: 0.8rem;
}

.search-input {
  width: 100%;
  padding: 0.5rem 0.7rem;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  outline: none;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.search-input:focus {
  border-color: #4f46e5;
  box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.12);
}

.machine-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.machine-list li {
  padding: 0.8rem;
  margin-bottom: 0.5rem;
  background: #f8f9fa;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.2s;
  border: 1px solid transparent;
}

.machine-list li:hover {
  background: #e9ecef;
}

.machine-list li.active {
  background: linear-gradient(135deg, #4f46e5, #06b6d4);
  color: white;
  border-color: rgba(255, 255, 255, 0.3);
}

.machine-code {
  display: block;
  font-weight: bold;
}

.machine-name {
  display: block;
  font-size: 0.8rem;
  color: #7f8c8d;
}

.machine-list li.active .machine-name {
  color: rgba(255, 255, 255, 0.8);
}

.status-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #2ecc71;
  margin-right: 6px;
}

/* 下单动效与按钮 */
.product-card.ordered {
  box-shadow: 0 0 0 4px rgba(76, 175, 80, 0.25), 0 16px 32px rgba(0, 0, 0, 0.16);
}

.product-card.shake {
  animation: shake 0.5s ease;
}

.actions {
  margin-top: 0.8rem;
  display: flex;
  justify-content: flex-end;
}

.order-btn {
  position: relative;
  appearance: none;
  border: none;
  background: linear-gradient(135deg, #22c55e, #06b6d4);
  color: #fff;
  padding: 0.5rem 0.9rem;
  border-radius: 10px;
  font-weight: 700;
  cursor: pointer;
  overflow: hidden;
  transition: transform 0.15s ease, box-shadow 0.15s ease, opacity 0.2s;
  box-shadow: 0 8px 20px rgba(34, 197, 94, 0.25);
}

.order-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.order-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 28px rgba(34, 197, 94, 0.32);
}

.btn-glow {
  position: absolute;
  inset: 0;
  background: radial-gradient(200px 60px at 0% 50%, rgba(255, 255, 255, 0.25), transparent 60%),
    radial-gradient(200px 60px at 100% 50%, rgba(255, 255, 255, 0.25), transparent 60%);
  pointer-events: none;
}

.btn-label {
  position: relative;
  z-index: 1;
}

.success-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
}

.success-pulse {
  background: rgba(46, 204, 113, 0.92);
  color: #fff;
  padding: 0.4rem 0.8rem;
  border-radius: 999px;
  font-weight: 800;
  animation: pop 0.8s ease;
  box-shadow: 0 12px 24px rgba(46, 204, 113, 0.35);
}

.confetti {
  position: absolute;
  width: 8px;
  height: 8px;
  background: #f59e0b;
  top: 50%;
  left: 50%;
  border-radius: 2px;
  animation: rise 1s ease forwards;
}

.confetti.c2 {
  background: #ef4444;
  animation-delay: 0.05s;
}

.confetti.c3 {
  background: #3b82f6;
  animation-delay: 0.1s;
}

.toast {
  position: fixed;
  top: 14px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.75);
  color: #fff;
  padding: 8px 14px;
  border-radius: 10px;
  font-weight: 700;
  z-index: 1000;
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.22);
}

@keyframes pop {
  0% {
    transform: scale(0.6);
    opacity: 0;
  }

  50% {
    transform: scale(1.06);
    opacity: 1;
  }

  100% {
    transform: scale(1);
    opacity: 1;
  }
}

@keyframes rise {
  0% {
    transform: translate(-50%, -50%) rotate(0deg);
    opacity: 0;
  }

  100% {
    transform: translate(-50%, -120%) rotate(260deg);
    opacity: 1;
  }
}

@keyframes shake {
  0% {
    transform: translateX(0);
  }

  25% {
    transform: translateX(-4px);
  }

  50% {
    transform: translateX(4px);
  }

  75% {
    transform: translateX(-2px);
  }

  100% {
    transform: translateX(0);
  }
}
</style>
