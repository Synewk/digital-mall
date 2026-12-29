<template>
  <div class="detail card" v-if="goods">
    <div class="left">
      <div class="big-img">
        <img v-if="goods.mainImage" :src="goods.mainImage" :alt="goods.name" />
        <div v-else class="ph">📱</div>
      </div>
    </div>
    <div class="right">
      <h2>{{ goods.name }}</h2>
      <p class="brand muted">{{ goods.brand }}</p>
      <div class="price-box">
        <span class="price big">¥{{ selectedSku ? selectedSku.price : goods.price }}</span>
      </div>

      <div class="block">
        <div class="block-label">规格</div>
        <div class="skus">
          <button
            v-for="s in goods.skus"
            :key="s.skuId"
            :class="['sku', selectedSkuId === s.skuId && 'active', s.stock <= 0 && 'disabled']"
            :disabled="s.stock <= 0"
            @click="selectSku(s)"
          >
            {{ s.specText }}
            <span class="stock">库存 {{ s.stock }}</span>
          </button>
        </div>
      </div>

      <div class="block">
        <div class="block-label">数量</div>
        <div class="qty">
          <button @click="qty = Math.max(1, qty - 1)">-</button>
          <input v-model.number="qty" type="number" min="1" />
          <button @click="qty++">+</button>
        </div>
      </div>

      <div class="actions">
        <button class="btn" :disabled="!selectedSku" @click="addToCart">加入购物车</button>
        <button class="btn btn-ghost" :disabled="!selectedSku" @click="buyNow">立即购买</button>
      </div>
      <p class="error" v-if="error">{{ error }}</p>
    </div>

    <div class="desc">
      <h3>商品详情</h3>
      <p>{{ goods.description || '暂无详细描述' }}</p>
    </div>
  </div>
  <div class="empty" v-else-if="!loading">商品不存在或已下架</div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { getGoodsDetail, addCart } from '../api'

const route = useRoute()
const router = useRouter()
const store = useStore()

const goods = ref(null)
const loading = ref(true)
const selectedSkuId = ref(null)
const qty = ref(1)
const error = ref('')

const selectedSku = computed(() =>
  goods.value ? goods.value.skus.find((s) => s.skuId === selectedSkuId.value) : null
)

function selectSku(sku) {
  selectedSkuId.value = sku.skuId
  qty.value = 1
}

async function load() {
  loading.value = true
  try {
    goods.value = await getGoodsDetail(route.params.id)
    if (goods.value.skus && goods.value.skus.length) {
      const first = goods.value.skus.find((s) => s.stock > 0) || goods.value.skus[0]
      selectedSkuId.value = first.skuId
    }
  } catch (e) {
    goods.value = null
  } finally {
    loading.value = false
  }
}

async function addToCart() {
  error.value = ''
  if (!store.getters['user/isLogin']) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (!selectedSku.value) {
    error.value = '请选择商品规格'
    return
  }
  try {
    await addCart({ skuId: selectedSku.value.skuId, quantity: qty.value })
    await store.dispatch('cart/refresh')
    alert('已加入购物车')
  } catch (e) {
    error.value = e.message
  }
}

function buyNow() {
  if (!store.getters['user/isLogin']) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  router.push({
    path: '/checkout',
    query: {
      goodsId: goods.value.goodsId,
      skuId: selectedSku.value.skuId,
      quantity: qty.value
    }
  })
}

onMounted(load)
</script>

<style scoped>
.detail { display: flex; flex-wrap: wrap; gap: 40px; }
.left { width: 380px; }
.big-img {
  width: 380px; height: 380px; background: #f3f4f6; border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
}
.big-img img { width: 100%; height: 100%; object-fit: cover; border-radius: 10px; }
.ph { font-size: 120px; }
.right { flex: 1; min-width: 300px; }
.right h2 { font-size: 22px; margin-bottom: 8px; }
.brand { margin-bottom: 16px; }
.price-box { background: #fef2f2; padding: 16px; border-radius: 8px; margin-bottom: 20px; }
.price.big { font-size: 28px; }
.block { margin-bottom: 20px; }
.block-label { font-weight: 600; margin-bottom: 10px; }
.skus { display: flex; flex-wrap: wrap; gap: 10px; }
.sku {
  border: 1px solid #d1d5db; background: #fff; border-radius: 8px;
  padding: 10px 14px; text-align: left;
}
.sku.active { border-color: #2563eb; color: #2563eb; background: #eff6ff; }
.sku.disabled { opacity: 0.5; cursor: not-allowed; }
.stock { display: block; font-size: 12px; color: #9ca3af; margin-top: 4px; }
.qty { display: flex; align-items: center; gap: 0; width: fit-content; border: 1px solid #d1d5db; border-radius: 6px; }
.qty button { width: 34px; height: 34px; background: #f9fafb; font-size: 16px; }
.qty input { width: 60px; height: 34px; text-align: center; border: none; border-left: 1px solid #d1d5db; border-right: 1px solid #d1d5db; }
.actions { display: flex; gap: 14px; margin-top: 24px; }
.error { color: #dc2626; margin-top: 12px; }
.desc { width: 100%; border-top: 1px solid #eef0f3; padding-top: 20px; margin-top: 10px; }
.desc h3 { margin-bottom: 12px; }
.desc p { color: #4b5563; line-height: 1.8; white-space: pre-wrap; }
</style>
