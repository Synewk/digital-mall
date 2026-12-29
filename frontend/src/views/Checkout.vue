<template>
  <div class="card">
    <h2 class="page-title">确认订单</h2>

    <h3 class="block-title">收货地址</h3>
    <div class="address-list">
      <div
        v-for="a in addresses"
        :key="a.addressId"
        :class="['addr', selectedAddressId === a.addressId && 'active']"
        @click="selectedAddressId = a.addressId"
      >
        <div class="addr-main">
          <span class="receiver">{{ a.receiver }}</span>
          <span class="phone">{{ a.phone }}</span>
          <span v-if="a.isDefault === 1" class="tag">默认</span>
        </div>
        <div class="addr-detail">{{ a.region }} {{ a.detail }}</div>
      </div>
      <button class="addr add" @click="showForm = !showForm">+ 新增地址</button>
    </div>

    <div class="addr-form" v-if="showForm">
      <input v-model="addrForm.receiver" placeholder="收货人" />
      <input v-model="addrForm.phone" placeholder="手机号" />
      <input v-model="addrForm.region" placeholder="省市区，如：江苏省镇江市" />
      <input v-model="addrForm.detail" placeholder="详细地址" />
      <label class="default-check">
        <input type="checkbox" v-model="addrForm.isDefault" :true-value="1" :false-value="0" />
        设为默认地址
      </label>
      <div class="form-actions">
        <button class="btn btn-sm" @click="saveAddress">保存</button>
        <button class="btn btn-sm btn-ghost" @click="showForm = false">取消</button>
      </div>
    </div>

    <h3 class="block-title">商品清单</h3>
    <table class="goods-table">
      <thead>
        <tr><th>商品</th><th>规格</th><th>单价</th><th>数量</th><th>小计</th></tr>
      </thead>
      <tbody>
        <tr v-for="(it, idx) in items" :key="idx">
          <td>{{ it.goodsName }}</td>
          <td>{{ it.specText }}</td>
          <td>¥{{ it.price }}</td>
          <td>{{ it.quantity }}</td>
          <td>¥{{ (it.price * it.quantity).toFixed(2) }}</td>
        </tr>
      </tbody>
    </table>

    <div class="remark">
      <span>订单备注：</span>
      <input v-model="remark" placeholder="选填" />
    </div>

    <div class="summary">
      <div>共 {{ totalCount }} 件商品</div>
      <div class="total">应付总额：<span class="price">¥{{ totalAmount.toFixed(2) }}</span></div>
      <button class="btn" :disabled="submitting || !selectedAddressId || !items.length" @click="submit">
        {{ submitting ? '提交中...' : '提交订单' }}
      </button>
    </div>
    <p class="error" v-if="error">{{ error }}</p>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  getCartList, getAddressList, addAddress, createOrder, getGoodsDetail
} from '../api'

const route = useRoute()
const router = useRouter()

const addresses = ref([])
const selectedAddressId = ref(null)
const items = ref([])
const cartIds = ref([])
const remark = ref('')
const submitting = ref(false)
const error = ref('')
const showForm = ref(false)
const addrForm = reactive({ receiver: '', phone: '', region: '', detail: '', isDefault: 0 })

const totalCount = computed(() => items.value.reduce((s, i) => s + i.quantity, 0))
const totalAmount = computed(() =>
  items.value.reduce((s, i) => s + i.price * i.quantity, 0)
)

async function loadAddresses() {
  addresses.value = await getAddressList()
  const def = addresses.value.find((a) => a.isDefault === 1)
  if (def) selectedAddressId.value = def.addressId
  else if (addresses.value.length) selectedAddressId.value = addresses.value[0].addressId
}

async function loadItems() {
  if (route.query.cartIds) {
    cartIds.value = route.query.cartIds.split(',').map(Number)
    const cart = await getCartList()
    items.value = cart
      .filter((c) => cartIds.value.includes(c.cartId))
      .map((c) => ({
        skuId: c.skuId,
        goodsName: c.goodsName,
        specText: c.specText,
        price: c.price,
        quantity: c.quantity
      }))
  } else if (route.query.skuId) {
    const detail = await getGoodsDetail(route.query.goodsId || '')
    // 直接购买：通过商品详情找到对应 SKU
    const sku = detail.skus.find((s) => s.skuId === Number(route.query.skuId))
    if (sku) {
      items.value = [{
        skuId: sku.skuId,
        goodsName: detail.name,
        specText: sku.specText,
        price: sku.price,
        quantity: Number(route.query.quantity) || 1
      }]
    }
  }
}

async function saveAddress() {
  if (!addrForm.receiver || !addrForm.phone || !addrForm.region || !addrForm.detail) {
    error.value = '请完整填写地址信息'
    return
  }
  try {
    const id = await addAddress({ ...addrForm })
    showForm.value = false
    Object.assign(addrForm, { receiver: '', phone: '', region: '', detail: '', isDefault: 0 })
    await loadAddresses()
    selectedAddressId.value = id
  } catch (e) {
    error.value = e.message
  }
}

async function submit() {
  error.value = ''
  submitting.value = true
  try {
    const payload = {
      addressId: selectedAddressId.value,
      items: items.value.map((i) => ({ skuId: i.skuId, quantity: i.quantity })),
      remark: remark.value
    }
    if (cartIds.value.length) payload.cartIds = cartIds.value
    const order = await createOrder(payload)
    router.push(`/orders/${order.orderId}`)
  } catch (e) {
    error.value = e.message || '下单失败'
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await loadAddresses()
  await loadItems()
})
</script>

<style scoped>
.page-title { margin-bottom: 20px; }
.block-title { margin: 24px 0 12px; font-size: 16px; }
.address-list { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
.addr {
  border: 1px solid #e5e7eb; border-radius: 8px; padding: 14px; cursor: pointer;
}
.addr.active { border-color: #2563eb; background: #eff6ff; }
.addr-main { display: flex; align-items: center; gap: 10px; margin-bottom: 6px; }
.receiver { font-weight: 600; }
.phone { color: #6b7280; font-size: 13px; }
.tag { background: #2563eb; color: #fff; font-size: 11px; padding: 1px 6px; border-radius: 4px; }
.addr-detail { color: #4b5563; font-size: 13px; }
.add {
  display: flex; align-items: center; justify-content: center;
  border: 1px dashed #9ca3af; color: #6b7280; min-height: 78px;
}
.addr-form {
  margin-top: 14px; display: grid; grid-template-columns: 1fr 1fr; gap: 10px;
  padding: 16px; background: #f9fafb; border-radius: 8px;
}
.addr-form input { padding: 9px 12px; border: 1px solid #d1d5db; border-radius: 6px; }
.default-check { grid-column: 1 / -1; font-size: 13px; color: #4b5563; }
.form-actions { grid-column: 1 / -1; display: flex; gap: 10px; }
.goods-table { width: 100%; border-collapse: collapse; }
.goods-table th, .goods-table td { padding: 12px 8px; border-bottom: 1px solid #f3f4f6; text-align: left; font-size: 14px; }
.goods-table th { color: #6b7280; font-weight: 500; }
.remark { display: flex; align-items: center; gap: 10px; margin: 18px 0; }
.remark input { flex: 1; padding: 9px 12px; border: 1px solid #d1d5db; border-radius: 6px; }
.summary {
  display: flex; align-items: center; justify-content: flex-end; gap: 24px;
  padding-top: 18px; border-top: 1px solid #eef0f3;
}
.total { font-size: 15px; }
.price { color: #dc2626; font-size: 24px; font-weight: 700; }
.error { color: #dc2626; margin-top: 10px; }
</style>
