<template>
  <div>
    <div class="filter card">
      <div class="filter-row">
        <span class="label">分类：</span>
        <button
          :class="['chip', query.categoryId == null && 'active']"
          @click="setCategory(null)"
        >全部</button>
        <button
          v-for="c in categories"
          :key="c.categoryId"
          :class="['chip', query.categoryId === c.categoryId && 'active']"
          @click="setCategory(c.categoryId)"
        >{{ c.name }}</button>
      </div>
      <div class="filter-row">
        <span class="label">搜索：</span>
        <input v-model="query.keyword" placeholder="输入商品名/品牌" @keyup.enter="search" />
        <button class="btn btn-sm" @click="search">搜索</button>
        <span class="label" style="margin-left: 20px">排序：</span>
        <select v-model="query.sort" @change="load">
          <option value="default">综合</option>
          <option value="priceAsc">价格从低到高</option>
          <option value="priceDesc">价格从高到低</option>
        </select>
      </div>
    </div>

    <div class="grid" v-if="list.length">
      <GoodsCard v-for="g in list" :key="g.goodsId" :goods="g" />
    </div>
    <div class="empty" v-else>没有找到相关商品</div>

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
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import GoodsCard from '../components/GoodsCard.vue'
import { getCategories, getGoodsPage } from '../api'

const route = useRoute()
const categories = ref([])
const list = ref([])
const total = ref(0)
const query = reactive({
  pageNum: 1,
  pageSize: 8,
  categoryId: route.query.categoryId ? Number(route.query.categoryId) : null,
  keyword: '',
  sort: 'default'
})

const totalPages = computed(() => Math.ceil(total.value / query.pageSize))

async function load() {
  const params = { ...query }
  if (params.categoryId == null) delete params.categoryId
  const page = await getGoodsPage(params)
  list.value = page.list
  total.value = page.total
}

function setCategory(id) {
  query.categoryId = id
  query.pageNum = 1
  load()
}

function search() {
  query.pageNum = 1
  load()
}

function changePage(p) {
  query.pageNum = p
  load()
}

watch(() => route.query.categoryId, (val) => {
  query.categoryId = val ? Number(val) : null
  query.pageNum = 1
  load()
})

onMounted(async () => {
  categories.value = await getCategories()
  load()
})
</script>

<style scoped>
.filter { margin-bottom: 20px; }
.filter-row { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; flex-wrap: wrap; }
.filter-row:last-child { margin-bottom: 0; }
.label { color: #6b7280; }
.chip {
  padding: 5px 14px;
  border-radius: 16px;
  background: #f3f4f6;
  color: #4b5563;
  font-size: 13px;
}
.chip.active { background: #2563eb; color: #fff; }
.filter-row input {
  padding: 7px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  width: 220px;
}
.filter-row select { padding: 7px 10px; border: 1px solid #d1d5db; border-radius: 6px; }
.grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
</style>
