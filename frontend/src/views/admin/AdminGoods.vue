<template>
  <div class="card">
    <div class="toolbar">
      <input v-model="query.keyword" placeholder="商品名称/品牌" @keyup.enter="search" />
      <select v-model="query.status" @change="search">
        <option value="">全部状态</option>
        <option :value="1">已上架</option>
        <option :value="0">已下架</option>
      </select>
      <button class="btn btn-sm" @click="search">查询</button>
      <button class="btn btn-sm" @click="openAdd">新增商品</button>
    </div>

    <table class="data-table">
      <thead>
        <tr>
          <th>编号</th><th>商品名称</th><th>分类</th><th>价格</th><th>库存</th><th>状态</th><th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="g in list" :key="g.goodsId">
          <td>{{ g.goodsId }}</td>
          <td>{{ g.name }}</td>
          <td>{{ categoryName(g.categoryId) }}</td>
          <td>¥{{ g.price }}</td>
          <td>{{ totalStock(g.goodsId) }}</td>
          <td>
            <span :class="['badge', g.status === 1 ? 'on' : 'off']">
              {{ g.status === 1 ? '上架' : '下架' }}
            </span>
          </td>
          <td>
            <button class="link" @click="openEdit(g)">编辑</button>
            <button class="link danger" @click="remove(g)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <div class="pagination" v-if="total > query.pageSize">
      <button :disabled="query.pageNum === 1" @click="changePage(query.pageNum - 1)">上一页</button>
      <span>{{ query.pageNum }} / {{ totalPages }}</span>
      <button :disabled="query.pageNum === totalPages" @click="changePage(query.pageNum + 1)">下一页</button>
    </div>

    <div class="modal-mask" v-if="showForm" @click.self="showForm = false">
      <div class="modal modal-lg">
        <h3>{{ form.goodsId ? '编辑商品' : '新增商品' }}</h3>
        <div class="form-grid">
          <div class="form-item">
            <label>商品名称 *</label>
            <input v-model="form.name" />
          </div>
          <div class="form-item">
            <label>品牌</label>
            <input v-model="form.brand" />
          </div>
          <div class="form-item">
            <label>分类 *</label>
            <select v-model="form.categoryId">
              <option v-for="c in categories" :key="c.categoryId" :value="c.categoryId">{{ c.name }}</option>
            </select>
          </div>
          <div class="form-item">
            <label>参考价格 *</label>
            <input v-model.number="form.price" type="number" min="0" step="0.01" />
          </div>
          <div class="form-item">
            <label>主图 URL（选填）</label>
            <input v-model="form.mainImage" placeholder="https://..." />
          </div>
          <div class="form-item">
            <label>状态</label>
            <select v-model.number="form.status">
              <option :value="1">上架</option>
              <option :value="0">下架</option>
            </select>
          </div>
          <div class="form-item full">
            <label>商品描述</label>
            <textarea v-model="form.description" rows="3"></textarea>
          </div>
        </div>

        <div class="sku-head">
          <h4>规格与库存</h4>
          <button class="btn btn-sm btn-ghost" @click="addSku">添加规格</button>
        </div>
        <table class="data-table">
          <thead>
            <tr><th>规格 JSON</th><th>价格</th><th>库存</th><th></th></tr>
          </thead>
          <tbody>
            <tr v-for="(s, i) in form.skus" :key="i">
              <td>
                <input v-model="s.specJson" placeholder='{"颜色":"黑色","容量":"256GB"}' />
              </td>
              <td><input v-model.number="s.price" type="number" min="0" step="0.01" /></td>
              <td><input v-model.number="s.stock" type="number" min="0" /></td>
              <td><button class="link danger" @click="form.skus.splice(i, 1)">移除</button></td>
            </tr>
          </tbody>
        </table>
        <p class="error" v-if="error">{{ error }}</p>
        <div class="modal-actions">
          <button class="btn" @click="save">保存</button>
          <button class="btn btn-ghost" @click="showForm = false">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import {
  adminGoodsPage, adminGoodsDetail, adminSaveGoods, adminDeleteGoods, adminCategoryList
} from '../../api'

const categories = ref([])
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 8, keyword: '', status: '' })
const showForm = ref(false)
const error = ref('')
const form = reactive({
  goodsId: null, categoryId: null, name: '', brand: '', price: 0,
  mainImage: '', description: '', status: 1, skus: []
})

const totalPages = computed(() => Math.ceil(total.value / query.pageSize))

function categoryName(id) {
  const c = categories.value.find((x) => x.categoryId === id)
  return c ? c.name : '-'
}

function totalStock() {
  // 列表接口不返回 SKU 明细，库存以详情为准；这里不做猜测
  return '查看详情'
}

async function load() {
  const params = { ...query }
  if (params.status === '') delete params.status
  const page = await adminGoodsPage(params)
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

function resetForm() {
  Object.assign(form, {
    goodsId: null, categoryId: categories.value[0]?.categoryId || null,
    name: '', brand: '', price: 0, mainImage: '', description: '',
    status: 1, skus: []
  })
}

function openAdd() {
  resetForm()
  addSku()
  error.value = ''
  showForm.value = true
}

async function openEdit(g) {
  const detail = await adminGoodsDetail(g.goodsId)
  Object.assign(form, {
    goodsId: detail.goodsId,
    categoryId: detail.categoryId,
    name: detail.name,
    brand: detail.brand || '',
    price: detail.price,
    mainImage: detail.mainImage || '',
    description: detail.description || '',
    status: detail.status,
    skus: (detail.skus || []).map((s) => ({
      skuId: s.skuId,
      specJson: s.specJson,
      price: s.price,
      stock: s.stock
    }))
  })
  error.value = ''
  showForm.value = true
}

function addSku() {
  form.skus.push({ skuId: null, specJson: '', price: form.price || 0, stock: 0 })
}

async function save() {
  error.value = ''
  if (!form.name || !form.categoryId || form.price == null) {
    error.value = '请填写商品名称、分类和参考价格'
    return
  }
  for (const s of form.skus) {
    if (!s.specJson || s.price == null || s.stock == null) {
      error.value = '请补全每个规格的 JSON、价格和库存'
      return
    }
    try {
      JSON.parse(s.specJson)
    } catch (e) {
      error.value = '规格 JSON 格式不正确：' + s.specJson
      return
    }
  }
  try {
    await adminSaveGoods({ ...form, skus: form.skus })
    showForm.value = false
    load()
  } catch (e) {
    error.value = e.message
  }
}

async function remove(g) {
  if (!confirm(`确定删除商品「${g.name}」吗？`)) return
  await adminDeleteGoods(g.goodsId)
  load()
}

onMounted(async () => {
  categories.value = await adminCategoryList()
  load()
})
</script>

<style scoped>
.toolbar { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.toolbar input, .toolbar select { padding: 8px 12px; border: 1px solid #d1d5db; border-radius: 6px; }
.data-table { width: 100%; border-collapse: collapse; }
.data-table th, .data-table td { padding: 11px 8px; border-bottom: 1px solid #eef0f3; text-align: left; font-size: 13px; }
.data-table th { color: #6b7280; font-weight: 500; }
.badge { padding: 2px 10px; border-radius: 12px; font-size: 12px; }
.badge.on { background: #dcfce7; color: #15803d; }
.badge.off { background: #f3f4f6; color: #6b7280; }
.link { color: #2563eb; font-size: 13px; margin-right: 12px; }
.link.danger { color: #dc2626; }
.pagination { display: flex; align-items: center; gap: 12px; justify-content: flex-end; margin-top: 16px; }
.pagination button { padding: 6px 12px; border: 1px solid #d1d5db; border-radius: 6px; background: #fff; }
.pagination button:disabled { opacity: 0.5; }
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,.4); display: flex; align-items: center; justify-content: center; z-index: 100; }
.modal { background: #fff; border-radius: 12px; padding: 24px; width: 560px; max-height: 88vh; overflow-y: auto; }
.modal-lg { width: 760px; }
.form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
.form-item { display: flex; flex-direction: column; gap: 6px; }
.form-item.full { grid-column: 1 / -1; }
.form-item label { font-size: 13px; color: #6b7280; }
.form-item input, .form-item select, .form-item textarea {
  padding: 8px 10px; border: 1px solid #d1d5db; border-radius: 6px;
}
.sku-head { display: flex; align-items: center; justify-content: space-between; margin: 20px 0 10px; }
.sku-head h4 { margin: 0; }
.modal-actions { display: flex; gap: 12px; justify-content: flex-end; margin-top: 18px; }
.error { color: #dc2626; font-size: 13px; margin-top: 10px; }
</style>
