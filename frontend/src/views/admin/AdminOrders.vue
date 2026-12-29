<template>
  <div class="card">
    <div class="toolbar">
      <input v-model="query.keyword" placeholder="订单号搜索" @keyup.enter="search" />
      <select v-model="query.status" @change="search">
        <option value="">全部状态</option>
        <option value="PENDING">待付款</option>
        <option value="PAID">已付款</option>
        <option value="SHIPPED">已发货</option>
        <option value="COMPLETED">已完成</option>
        <option value="CANCELLED">已取消</option>
      </select>
      <button class="btn btn-sm" @click="search">查询</button>
    </div>

    <table class="data-table">
      <thead>
        <tr>
          <th>订单号</th><th>金额</th><th>状态</th><th>下单时间</th><th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="o in list" :key="o.orderId">
          <td>{{ o.orderNo }}</td>
          <td>¥{{ o.totalAmount }}</td>
          <td>{{ o.statusText }}</td>
          <td>{{ o.createTime }}</td>
          <td>
            <button class="link" @click="view(o)">详情</button>
            <button v-if="o.status === 'PAID'" class="link" @click="changeStatus(o, 'SHIPPED')">发货</button>
            <button v-if="o.status === 'SHIPPED'" class="link" @click="changeStatus(o, 'COMPLETED')">完成</button>
            <button v-if="o.status === 'PENDING'" class="link danger" @click="changeStatus(o, 'CANCELLED')">取消</button>
          </td>
        </tr>
      </tbody>
    </table>

    <div class="pagination" v-if="total > query.pageSize">
      <button :disabled="query.pageNum === 1" @click="changePage(query.pageNum - 1)">上一页</button>
      <span>{{ query.pageNum }} / {{ totalPages }}</span>
      <button :disabled="query.pageNum === totalPages" @click="changePage(query.pageNum + 1)">下一页</button>
    </div>

    <div class="modal-mask" v-if="detail" @click.self="detail = null">
      <div class="modal modal-lg">
        <h3>订单详情</h3>
        <div class="info">
          <div><span>订单号：</span>{{ detail.orderNo }}</div>
          <div><span>状态：</span>{{ detail.statusText }}</div>
          <div><span>下单时间：</span>{{ detail.createTime }}</div>
          <div v-if="detail.address">
            <span>收货：</span>{{ detail.address.receiver }} {{ detail.address.phone }}
            {{ detail.address.region }} {{ detail.address.detail }}
          </div>
        </div>
        <table class="data-table">
          <thead>
            <tr><th>商品</th><th>规格</th><th>单价</th><th>数量</th><th>小计</th></tr>
          </thead>
          <tbody>
            <tr v-for="it in detail.items" :key="it.itemId">
              <td>{{ it.goodsName }}</td>
              <td>{{ it.specText }}</td>
              <td>¥{{ it.price }}</td>
              <td>{{ it.quantity }}</td>
              <td>¥{{ (it.price * it.quantity).toFixed(2) }}</td>
            </tr>
          </tbody>
        </table>
        <div class="modal-actions">
          <button class="btn btn-ghost" @click="detail = null">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { adminOrderPage, adminOrderDetail, adminUpdateOrderStatus } from '../../api'

const list = ref([])
const total = ref(0)
const detail = ref(null)
const query = reactive({ pageNum: 1, pageSize: 8, keyword: '', status: '' })
const totalPages = computed(() => Math.ceil(total.value / query.pageSize))

async function load() {
  const params = { ...query }
  if (!params.status) delete params.status
  const page = await adminOrderPage(params)
  list.value = page.list
  total.value = page.total
}

function search() {
  query.pageNum = 1
  load()
}

function changePage(p) {
  query.pageNum = p
  load()
}

async function view(o) {
  detail.value = await adminOrderDetail(o.orderId)
}

async function changeStatus(o, status) {
  const text = { SHIPPED: '发货', COMPLETED: '确认完成', CANCELLED: '取消订单' }[status]
  if (!confirm(`确定执行「${text}」操作吗？`)) return
  await adminUpdateOrderStatus(o.orderId, status)
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.toolbar input, .toolbar select { padding: 8px 12px; border: 1px solid #d1d5db; border-radius: 6px; }
.data-table { width: 100%; border-collapse: collapse; }
.data-table th, .data-table td { padding: 11px 8px; border-bottom: 1px solid #eef0f3; text-align: left; font-size: 13px; }
.data-table th { color: #6b7280; font-weight: 500; }
.link { color: #2563eb; font-size: 13px; margin-right: 12px; }
.link.danger { color: #dc2626; }
.pagination { display: flex; align-items: center; gap: 12px; justify-content: flex-end; margin-top: 16px; }
.pagination button { padding: 6px 12px; border: 1px solid #d1d5db; border-radius: 6px; background: #fff; }
.pagination button:disabled { opacity: 0.5; }
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,.4); display: flex; align-items: center; justify-content: center; z-index: 100; }
.modal { background: #fff; border-radius: 12px; padding: 24px; width: 640px; max-height: 88vh; overflow-y: auto; }
.modal-lg { width: 760px; }
.info { display: grid; gap: 8px; margin-bottom: 16px; font-size: 14px; color: #4b5563; }
.info span { color: #9ca3af; }
.modal-actions { display: flex; gap: 12px; justify-content: flex-end; margin-top: 18px; }
</style>
