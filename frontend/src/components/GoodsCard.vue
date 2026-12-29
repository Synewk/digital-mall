<template>
  <router-link :to="`/goods/${goods.goodsId}`" class="goods-card">
    <div class="img">
      <img v-if="goods.mainImage" :src="goods.mainImage" :alt="goods.name" />
      <div v-else class="placeholder">📱</div>
    </div>
    <div class="info">
      <div class="name">{{ goods.name }}</div>
      <div class="brand muted">{{ goods.brand }}</div>
      <div class="row">
        <span class="price">¥{{ goods.price }}</span>
      </div>
    </div>
  </router-link>
</template>

<script setup>
defineProps({
  goods: { type: Object, required: true }
})
</script>

<style scoped>
.goods-card {
  background: #fff;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  transition: transform 0.15s, box-shadow 0.15s;
  display: block;
}
.goods-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}
.img {
  height: 170px;
  background: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
}
.img img { width: 100%; height: 100%; object-fit: cover; }
.placeholder { font-size: 56px; }
.info { padding: 12px 14px 14px; }
.name {
  font-size: 14px;
  font-weight: 600;
  line-height: 1.4;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.brand { font-size: 12px; margin: 4px 0 8px; }
.row { display: flex; align-items: center; justify-content: space-between; }
.price { font-size: 17px; }
</style>
