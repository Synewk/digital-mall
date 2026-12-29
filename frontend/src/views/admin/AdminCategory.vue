<template>
  <div class="card">
    <div class="toolbar">
      <h2 class="page-title">分类管理</h2>
      <button class="btn btn-sm" @click="openAdd">新增分类</button>
    </div>

    <table class="data-table">
      <thead>
        <tr><th>编号</th><th>分类名称</th><th>父分类</th><th>排序</th><th>状态</th><th>操作</th></tr>
      </thead>
      <tbody>
        <tr v-for="c in list" :key="c.categoryId">
          <td>{{ c.categoryId }}</td>
          <td>{{ c.name }}</td>
          <td>{{ c.parentId === 0 ? '一级分类' : parentName(c.parentId) }}</td>
          <td>{{ c.sort }}</td>
          <td>
            <span :class="['badge', c.status === 1 ? 'on' : 'off']">
              {{ c.status === 1 ? '启用' : '停用' }}
            </span>
          </td>
          <td>
            <button class="link" @click="openEdit(c)">编辑</button>
            <button class="link danger" @click="remove(c)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <div class="modal-mask" v-if="showForm" @click.self="showForm = false">
      <div class="modal">
        <h3>{{ form.categoryId ? '编辑分类' : '新增分类' }}</h3>
        <div class="form-item">
          <label>分类名称 *</label>
          <input v-model="form.name" />
        </div>
        <div class="form-item">
          <label>父分类</label>
          <select v-model.number="form.parentId">
            <option :value="0">一级分类</option>
            <option v-for="c in list" :key="c.categoryId" :value="c.categoryId">{{ c.name }}</option>
          </select>
        </div>
        <div class="form-item">
          <label>排序（数字越小越靠前）</label>
          <input v-model.number="form.sort" type="number" />
        </div>
        <div class="form-item">
          <label>状态</label>
          <select v-model.number="form.status">
            <option :value="1">启用</option>
            <option :value="0">停用</option>
          </select>
        </div>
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
import { onMounted, reactive, ref } from 'vue'
import {
  adminCategoryList, adminSaveCategory, adminDeleteCategory
} from '../../api'

const list = ref([])
const showForm = ref(false)
const error = ref('')
const form = reactive({ categoryId: null, name: '', parentId: 0, sort: 0, status: 1 })

function parentName(id) {
  const p = list.value.find((c) => c.categoryId === id)
  return p ? p.name : '-'
}

async function load() {
  list.value = await adminCategoryList()
}

function openAdd() {
  Object.assign(form, { categoryId: null, name: '', parentId: 0, sort: 0, status: 1 })
  error.value = ''
  showForm.value = true
}

function openEdit(c) {
  Object.assign(form, {
    categoryId: c.categoryId,
    name: c.name,
    parentId: c.parentId,
    sort: c.sort ?? 0,
    status: c.status ?? 1
  })
  error.value = ''
  showForm.value = true
}

async function save() {
  if (!form.name) {
    error.value = '请输入分类名称'
    return
  }
  try {
    await adminSaveCategory({ ...form })
    showForm.value = false
    load()
  } catch (e) {
    error.value = e.message
  }
}

async function remove(c) {
  if (!confirm(`确定删除分类「${c.name}」吗？`)) return
  try {
    await adminDeleteCategory(c.categoryId)
    load()
  } catch (e) {
    alert(e.message)
  }
}

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-title { margin: 0; }
.data-table { width: 100%; border-collapse: collapse; }
.data-table th, .data-table td { padding: 11px 8px; border-bottom: 1px solid #eef0f3; text-align: left; font-size: 13px; }
.data-table th { color: #6b7280; font-weight: 500; }
.badge { padding: 2px 10px; border-radius: 12px; font-size: 12px; }
.badge.on { background: #dcfce7; color: #15803d; }
.badge.off { background: #f3f4f6; color: #6b7280; }
.link { color: #2563eb; font-size: 13px; margin-right: 12px; }
.link.danger { color: #dc2626; }
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,.4); display: flex; align-items: center; justify-content: center; z-index: 100; }
.modal { background: #fff; border-radius: 12px; padding: 24px; width: 440px; }
.form-item { margin-bottom: 14px; display: flex; flex-direction: column; gap: 6px; }
.form-item label { font-size: 13px; color: #6b7280; }
.form-item input, .form-item select { padding: 9px 12px; border: 1px solid #d1d5db; border-radius: 6px; }
.modal-actions { display: flex; gap: 12px; justify-content: flex-end; margin-top: 18px; }
.error { color: #dc2626; font-size: 13px; }
</style>
