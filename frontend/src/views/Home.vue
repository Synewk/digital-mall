<template>
  <div>
    <div class="banner">
      <div>
        <h1>数码好物，一站购齐</h1>
        <p>手机 · 电脑 · 智能穿戴 · 配件，正品保障，极速发货</p>
        <router-link to="/goods" class="btn">去逛逛</router-link>
      </div>
      <div class="banner-emoji">📱💻🎧</div>
    </div>

    <div class="section">
      <div class="section-head">
        <h3>商品分类</h3>
        <router-link to="/goods" class="more">查看全部 ›</router-link>
      </div>
      <div class="categories">
        <router-link
          v-for="c in categories"
          :key="c.categoryId"
          :to="{ path: '/goods', query: { categoryId: c.categoryId } }"
          class="cat-item"
        >
          <span class="cat-icon">{{ iconMap[c.categoryId] || '🛍️' }}</span>
          <span>{{ c.name }}</span>
        </router-link>
      </div>
    </div>

    <div class="section">
      <div class="section-head">
        <h3>热门商品</h3>
      </div>
      <div class="grid">
        <GoodsCard v-for="g in goods" :key="g.goodsId" :goods="g" />
      </div>
      <div class="empty" v-if="!goods.length">暂无商品</div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import GoodsCard from '../components/GoodsCard.vue'
import { getCategories, getGoodsPage } from '../api'

const categories = ref([])
const goods = ref([])
const iconMap = { 1: '📱', 2: '💻', 3: '⌚', 4: '🎧' }

onMounted(async () => {
  try {
    categories.value = await getCategories()
    const page = await getGoodsPage({ pageNum: 1, pageSize: 8 })
    goods.value = page.list
  } catch (e) {
    // 接口异常时页面保持空态
  }
})
</script>

<style scoped>
.banner {
  background: linear-gradient(120deg, #1d4ed8, #3b82f6);
  color: #fff;
  border-radius: 14px;
  padding: 44px 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 26px;
}
.banner h1 { font-size: 30px; margin-bottom: 12px; }
.banner p { opacity: 0.9; margin-bottom: 22px; }
.banner .btn { background: #fff; color: #1d4ed8; }
.banner-emoji { font-size: 64px; letter-spacing: 10px; }
.section { margin-bottom: 30px; }
.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.section-head h3 { font-size: 18px; }
.more { color: #2563eb; font-size: 13px; }
.categories {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.cat-item {
  background: #fff;
  border-radius: 10px;
  padding: 24px;
  text-align: center;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}
.cat-item:hover { color: #2563eb; }
.cat-icon { display: block; font-size: 34px; margin-bottom: 10px; }
.grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
</style>
