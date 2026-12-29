<template>
  <div class="card">
    <div class="head">
      <h2 class="page-title">收货地址</h2>
      <button class="btn btn-sm" @click="openAdd">新增地址</button>
    </div>

    <div v-for="a in addresses" :key="a.addressId" class="addr-item">
      <div class="info">
        <div class="line1">
          <b>{{ a.receiver }}</b>
          <span>{{ a.phone }}</span>
          <span v-if="a.isDefault === 1" class="tag">默认</span>
        </div>
        <div class="line2">{{ a.region }} {{ a.detail }}</div>
      </div>
      <div class="ops">
        <button v-if="a.isDefault !== 1" class="link" @click="setDefault(a)">设为默认</button>
        <button class="link" @click="openEdit(a)">编辑</button>
        <button class="link danger" @click="remove(a)">删除</button>
      </div>
    </div>
    <div class="empty" v-if="!addresses.length">还没有收货地址</div>

    <div class="modal-mask" v-if="showForm" @click.self="showForm = false">
      <div class="modal">
        <h3>{{ editing ? '编辑地址' : '新增地址' }}</h3>
        <div class="form-item">
          <label>收货人</label>
          <input v-model="form.receiver" placeholder="请输入姓名" />
        </div>
        <div class="form-item">
          <label>手机号</label>
          <input v-model="form.phone" placeholder="11 位手机号" />
        </div>
        <div class="form-item">
          <label>所在地区</label>
          <input v-model="form.region" placeholder="如：江苏省镇江市" />
        </div>
        <div class="form-item">
          <label>详细地址</label>
          <input v-model="form.detail" placeholder="街道、门牌号等" />
        </div>
        <label class="default-check">
          <input type="checkbox" v-model="form.isDefault" :true-value="1" :false-value="0" />
          设为默认地址
        </label>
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
  getAddressList, addAddress, updateAddress, deleteAddress
} from '../api'

const addresses = ref([])
const showForm = ref(false)
const editing = ref(null)
const error = ref('')
const form = reactive({ receiver: '', phone: '', region: '', detail: '', isDefault: 0 })

async function load() {
  addresses.value = await getAddressList()
}

function openAdd() {
  editing.value = null
  Object.assign(form, { receiver: '', phone: '', region: '', detail: '', isDefault: 0 })
  error.value = ''
  showForm.value = true
}

function openEdit(a) {
  editing.value = a
  Object.assign(form, {
    receiver: a.receiver,
    phone: a.phone,
    region: a.region,
    detail: a.detail,
    isDefault: a.isDefault
  })
  error.value = ''
  showForm.value = true
}

async function save() {
  if (!form.receiver || !form.phone || !form.region || !form.detail) {
    error.value = '请完整填写地址信息'
    return
  }
  if (!/^1[3-9]\d{9}$/.test(form.phone)) {
    error.value = '手机号格式不正确'
    return
  }
  try {
    if (editing.value) {
      await updateAddress(editing.value.addressId, { ...form })
    } else {
      await addAddress({ ...form })
    }
    showForm.value = false
    load()
  } catch (e) {
    error.value = e.message
  }
}

async function setDefault(a) {
  await updateAddress(a.addressId, {
    receiver: a.receiver,
    phone: a.phone,
    region: a.region,
    detail: a.detail,
    isDefault: 1
  })
  load()
}

async function remove(a) {
  if (!confirm('确定删除该地址吗？')) return
  await deleteAddress(a.addressId)
  load()
}

onMounted(load)
</script>

<style scoped>
.head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 18px; }
.page-title { margin: 0; }
.addr-item {
  display: flex; align-items: center; justify-content: space-between;
  border: 1px solid #e5e7eb; border-radius: 10px; padding: 16px 18px; margin-bottom: 12px;
}
.line1 { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; }
.line1 span { color: #6b7280; font-size: 13px; }
.tag { background: #2563eb; color: #fff; font-size: 11px; padding: 1px 6px; border-radius: 4px; }
.line2 { color: #4b5563; font-size: 14px; }
.ops { display: flex; gap: 14px; }
.link { color: #2563eb; font-size: 13px; }
.link.danger { color: #dc2626; }
.modal-mask {
  position: fixed; inset: 0; background: rgba(0, 0, 0, 0.4);
  display: flex; align-items: center; justify-content: center; z-index: 100;
}
.modal { background: #fff; border-radius: 12px; padding: 24px; width: 440px; }
.modal h3 { margin-bottom: 18px; }
.form-item { margin-bottom: 14px; }
.form-item label { display: block; font-size: 13px; color: #6b7280; margin-bottom: 6px; }
.form-item input { width: 100%; padding: 9px 12px; border: 1px solid #d1d5db; border-radius: 6px; }
.default-check { font-size: 13px; color: #4b5563; }
.error { color: #dc2626; font-size: 13px; margin: 10px 0; }
.modal-actions { display: flex; gap: 12px; margin-top: 18px; justify-content: flex-end; }
</style>
