<template>
  <div class="card">
    <h2 class="page-title">我的购物车</h2>
    <template v-if="items.length">
    <div class="cart-head">
      <label class="check-all">
        <input type="checkbox" :checked="allChecked" @change="toggleAll" /> 全选
      </label>
      <span class="col-info">商品信息</span>
      <span class="col-price">单价</span>
      <span class="col-qty">数量</span>
      <span class="col-sub">小计</span>
      <span class="col-op">操作</span>
    </div>

    <div v-for="item in items" :key="item.cartId" class="cart-row">
      <input type="checkbox" :checked="selected.includes(item.cartId)" @change="toggleOne(item.cartId)" />
      <div class="col-info">
        <div class="thumb">{{ item.mainImage ? '' : '📦' }}</div>
        <div>
          <router-link :to="`/goods/${item.goodsId}`" class="name">{{ item.goodsName }}</router-link>
          <p class="spec">{{ item.specText }}</p>
        </div>
      </div>
      <div class="col-price">¥{{ item.price }}</div>
      <div class="col-qty">
        <div class="qty">
          <button @click="changeQty(item, item.quantity - 1)">-</button>
          <input v-model.number="item.quantity" @change="changeQty(item, item.quantity)" />
          <button @click="changeQty(item, item.quantity + 1)">+</button>
        </div>
      </div>
      <div class="col-sub">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
      <div class="col-op">
        <button class="link-danger" @click="remove(item)">删除</button>
      </div>
    </div>

    <div class="cart-footer">
      <label class="check-all">
        <input type="checkbox" :checked="allChecked" @change="toggleAll" /> 全选
      </label>
      <div class="total">
        已选 {{ selected.length }} 件，合计：
        <span class="price">¥{{ totalAmount.toFixed(2) }}</span>
      </div>
      <button class="btn" :disabled="!selected.length" @click="checkout">去结算</button>
    </div>
    </template>
    <div class="empty" v-else>
      购物车还是空的，<router-link to="/goods">去逛逛</router-link>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { updateCart, deleteCart } from '../api'

const router = useRouter()
const store = useStore()
const items = computed(() => store.state.cart.items)
const selected = ref([])

const allChecked = computed(() => items.value.length > 0 && selected.value.length === items.value.length)
const totalAmount = computed(() =>
  items.value
    .filter((i) => selected.value.includes(i.cartId))
    .reduce((sum, i) => sum + i.price * i.quantity, 0)
)

function toggleOne(id) {
  if (selected.value.includes(id)) {
    selected.value = selected.value.filter((x) => x !== id)
  } else {
    selected.value.push(id)
  }
}

function toggleAll(e) {
  selected.value = e.target.checked ? items.value.map((i) => i.cartId) : []
}

async function changeQty(item, qty) {
  if (qty < 1) return
  try {
    await updateCart(item.cartId, { quantity: qty })
    await store.dispatch('cart/refresh')
  } catch (e) {
    alert(e.message)
  }
}

async function remove(item) {
  if (!confirm('确定删除该商品吗？')) return
  await deleteCart(item.cartId)
  selected.value = selected.value.filter((id) => id !== item.cartId)
  await store.dispatch('cart/refresh')
}

function checkout() {
  router.push({ path: '/checkout', query: { cartIds: selected.value.join(',') } })
}

onMounted(async () => {
  await store.dispatch('cart/refresh')
  selected.value = items.value.map((i) => i.cartId)
})
</script>

<style scoped>
.page-title { margin-bottom: 18px; }
.cart-head, .cart-row {
  display: grid;
  grid-template-columns: 50px 2fr 1fr 1.2fr 1fr 80px;
  align-items: center;
  gap: 10px;
  padding: 14px 0;
}
.cart-head { color: #6b7280; font-size: 13px; border-bottom: 1px solid #eef0f3; }
.cart-row { border-bottom: 1px solid #f3f4f6; }
.col-info { display: flex; gap: 12px; }
.thumb {
  width: 56px; height: 56px; background: #f3f4f6; border-radius: 8px;
  display: flex; align-items: center; justify-content: center; font-size: 26px;
}
.name { color: #111827; font-weight: 500; }
.spec { color: #9ca3af; font-size: 12px; margin-top: 4px; }
.qty { display: flex; align-items: center; width: fit-content; border: 1px solid #d1d5db; border-radius: 6px; }
.qty button { width: 28px; height: 28px; background: #f9fafb; }
.qty input { width: 46px; height: 28px; text-align: center; border: none; border-left: 1px solid #d1d5db; border-right: 1px solid #d1d5db; }
.col-sub { font-weight: 600; color: #dc2626; }
.link-danger { color: #dc2626; font-size: 13px; }
.cart-footer {
  display: flex; align-items: center; justify-content: flex-end; gap: 20px;
  padding-top: 18px;
}
.total { font-size: 14px; }
.price { color: #dc2626; font-size: 22px; font-weight: 700; }
</style>
