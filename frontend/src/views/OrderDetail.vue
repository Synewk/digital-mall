<template>
  <div class="card" v-if="order">
    <div class="head">
      <h2>订单详情</h2>
      <span :class="['status', statusClass(order.status)]">{{ order.statusText }}</span>
    </div>

    <div class="info-grid">
      <div><span>订单编号：</span>{{ order.orderNo }}</div>
      <div><span>下单时间：</span>{{ order.createTime }}</div>
      <div v-if="order.payTime"><span>支付时间：</span>{{ order.payTime }}</div>
      <div v-if="order.remark"><span>备注：</span>{{ order.remark }}</div>
    </div>

    <h3 class="block-title">收货信息</h3>
    <div class="addr" v-if="order.address">
      <b>{{ order.address.receiver }}</b>
      <span>{{ order.address.phone }}</span>
      <p>{{ order.address.region }} {{ order.address.detail }}</p>
    </div>

    <h3 class="block-title">商品明细</h3>
    <table class="goods-table">
      <thead>
        <tr><th>商品</th><th>规格</th><th>单价</th><th>数量</th><th>小计</th></tr>
      </thead>
      <tbody>
        <tr v-for="it in order.items" :key="it.itemId">
          <td>{{ it.goodsName }}</td>
          <td>{{ it.specText }}</td>
          <td>¥{{ it.price }}</td>
          <td>{{ it.quantity }}</td>
          <td>¥{{ (it.price * it.quantity).toFixed(2) }}</td>
        </tr>
      </tbody>
    </table>

    <div class="total-row">
      订单总额：<span class="price">¥{{ order.totalAmount }}</span>
    </div>

    <div class="actions">
      <router-link to="/orders" class="btn btn-ghost">返回订单列表</router-link>
      <button v-if="order.status === 'PENDING'" class="btn" @click="pay">立即支付</button>
      <button v-if="order.status === 'PENDING'" class="btn btn-ghost" @click="cancel">取消订单</button>
    </div>
  </div>
  <div class="empty" v-else>订单不存在</div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderDetail, payOrder, cancelOrder } from '../api'

const route = useRoute()
const router = useRouter()
const order = ref(null)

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
  try {
    order.value = await getOrderDetail(route.params.id)
  } catch (e) {
    order.value = null
  }
}

async function pay() {
  await payOrder(route.params.id)
  load()
}

async function cancel() {
  if (!confirm('确定取消该订单吗？')) return
  await cancelOrder(route.params.id)
  load()
}

onMounted(load)
</script>

<style scoped>
.head { display: flex; align-items: center; gap: 14px; margin-bottom: 18px; }
.status { font-weight: 600; }
.st-pending { color: #d97706; }
.st-paid { color: #2563eb; }
.st-shipped { color: #7c3aed; }
.st-done { color: #059669; }
.st-cancel { color: #9ca3af; }
.info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; color: #4b5563; font-size: 14px; }
.info-grid span { color: #9ca3af; }
.block-title { margin: 24px 0 12px; font-size: 16px; }
.addr { background: #f9fafb; border-radius: 8px; padding: 14px 16px; }
.addr b { margin-right: 14px; }
.addr span { color: #6b7280; }
.addr p { margin-top: 8px; color: #4b5563; }
.goods-table { width: 100%; border-collapse: collapse; }
.goods-table th, .goods-table td { padding: 12px 8px; border-bottom: 1px solid #f3f4f6; text-align: left; font-size: 14px; }
.goods-table th { color: #6b7280; font-weight: 500; }
.total-row { text-align: right; margin-top: 18px; font-size: 15px; }
.price { color: #dc2626; font-size: 22px; font-weight: 700; }
.actions { display: flex; gap: 12px; justify-content: flex-end; margin-top: 22px; }
</style>
