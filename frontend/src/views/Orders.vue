<template>
  <div class="card">
    <h2 class="page-title">我的订单</h2>
    <div class="tabs">
      <button
        v-for="t in tabs"
        :key="t.value"
        :class="['tab', query.status === t.value && 'active']"
        @click="switchTab(t.value)"
      >{{ t.label }}</button>
    </div>

    <div v-for="o in list" :key="o.orderId" class="order-box">
      <div class="order-head">
        <span class="order-no">订单号：{{ o.orderNo }}</span>
        <span class="time">{{ o.createTime }}</span>
        <span :class="['status', statusClass(o.status)]">{{ o.statusText }}</span>
      </div>
      <div class="order-items">
        <div v-for="it in o.items" :key="it.itemId" class="item">
          <div class="thumb">📦</div>
          <div class="info">
            <div class="name">{{ it.goodsName }}</div>
            <div class="spec">{{ it.specText }}</div>
          </div>
          <div class="price">¥{{ it.price }}</div>
          <div class="qty">×{{ it.quantity }}</div>
          <div class="sub">¥{{ (it.price * it.quantity).toFixed(2) }}</div>
        </div>
      </div>
      <div class="order-foot">
        <span>合计：<b class="price">¥{{ o.totalAmount }}</b></span>
        <div class="actions">
          <router-link :to="`/orders/${o.orderId}`" class="btn btn-sm btn-ghost">订单详情</router-link>
          <button v-if="o.status === 'PENDING'" class="btn btn-sm" @click="pay(o)">立即支付</button>
          <button v-if="o.status === 'PENDING'" class="btn btn-sm btn-ghost" @click="cancel(o)">取消订单</button>
        </div>
      </div>
    </div>

    <div class="empty" v-if="!list.length">暂无订单</div>

    <div class="pagination" v-if="total > query.pageSize">
      <button :disabled="query.pageNum === 1" @click="changePage(query.pageNum - 1)">上一页</button>
      <button
        v-for="p in totalPages"
        :key="p"
        :class="['active', p === query.pageNum]"
        @click="changePage(p)"
      >{{ p }}</button>
      <button :disabled="query.pageNum === totalPages" @click="changePage(query.pageNum + 1)">下一页</button>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { getMyOrders, payOrder, cancelOrder } from '../api'

const tabs = [
  { label: '全部', value: '' },
  { label: '待付款', value: 'PENDING' },
  { label: '已付款', value: 'PAID' },
  { label: '已发货', value: 'SHIPPED' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' }
]

const query = reactive({ pageNum: 1, pageSize: 5, status: '' })
const list = ref([])
const total = ref(0)
const totalPages = computed(() => Math.ceil(total.value / query.pageSize))

function statusClass(s) {
  return {
    PENDING: 'st-pending',
    PAID: 'st-paid',
    SHIPPED: 'st-shipped',
    COMPLETED: 'st-done',
    CANCELLED: 'st-cancel'
  }[s]
}

async function load() {
  const params = { ...query }
  if (!params.status) delete params.status
  const page = await getMyOrders(params)
  list.value = page.list
  total.value = page.total
}

function switchTab(status) {
  query.status = status
  query.pageNum = 1
  load()
}

function changePage(p) {
  query.pageNum = p
  load()
}

async function pay(o) {
  await payOrder(o.orderId)
  alert('支付成功（模拟支付）')
  load()
}

async function cancel(o) {
  if (!confirm('确定取消该订单吗？库存将回补。')) return
  await cancelOrder(o.orderId)
  load()
}

onMounted(load)
</script>

<style scoped>
.page-title { margin-bottom: 16px; }
.tabs { display: flex; gap: 8px; margin-bottom: 18px; flex-wrap: wrap; }
.tab { padding: 6px 16px; border-radius: 16px; background: #f3f4f6; color: #4b5563; font-size: 13px; }
.tab.active { background: #2563eb; color: #fff; }
.order-box { border: 1px solid #e5e7eb; border-radius: 10px; margin-bottom: 16px; overflow: hidden; }
.order-head {
  display: flex; align-items: center; gap: 16px;
  background: #f9fafb; padding: 12px 16px; font-size: 13px; color: #6b7280;
}
.order-no { font-weight: 500; color: #374151; }
.status { margin-left: auto; font-weight: 600; }
.st-pending { color: #d97706; }
.st-paid { color: #2563eb; }
.st-shipped { color: #7c3aed; }
.st-done { color: #059669; }
.st-cancel { color: #9ca3af; }
.order-items { padding: 8px 16px; }
.item { display: flex; align-items: center; gap: 14px; padding: 12px 0; border-bottom: 1px solid #f3f4f6; }
.thumb { width: 48px; height: 48px; background: #f3f4f6; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 24px; }
.info { flex: 1; }
.name { font-weight: 500; }
.spec { color: #9ca3af; font-size: 12px; margin-top: 4px; }
.price, .qty, .sub { width: 90px; text-align: right; font-size: 14px; }
.sub { color: #dc2626; font-weight: 600; }
.order-foot { display: flex; align-items: center; justify-content: space-between; padding: 12px 16px; }
.price { color: #dc2626; }
.actions { display: flex; gap: 10px; }
.pagination { display: flex; gap: 8px; justify-content: center; margin-top: 18px; }
.pagination button { padding: 6px 12px; border: 1px solid #d1d5db; border-radius: 6px; background: #fff; }
.pagination button.active { background: #2563eb; color: #fff; border-color: #2563eb; }
.pagination button:disabled { opacity: 0.5; cursor: not-allowed; }
</style>
