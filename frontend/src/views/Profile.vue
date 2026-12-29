<template>
  <div class="card" v-if="profile">
    <h2 class="page-title">个人中心</h2>
    <div class="avatar">{{ (profile.nickname || profile.username).slice(0, 1).toUpperCase() }}</div>
    <div class="form-item">
      <label>用户名</label>
      <input :value="profile.username" disabled />
    </div>
    <div class="form-item">
      <label>昵称</label>
      <input v-model="form.nickname" placeholder="请输入昵称" />
    </div>
    <div class="form-item">
      <label>手机号</label>
      <input v-model="form.phone" placeholder="选填" />
    </div>
    <div class="form-item">
      <label>角色</label>
      <input :value="profile.role === 'ADMIN' ? '管理员' : '普通用户'" disabled />
    </div>
    <p class="error" v-if="error">{{ error }}</p>
    <button class="btn" @click="save">保存修改</button>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getProfile, updateProfile } from '../api'

const profile = ref(null)
const form = reactive({ nickname: '', phone: '' })
const error = ref('')

async function load() {
  profile.value = await getProfile()
  form.nickname = profile.value.nickname || ''
  form.phone = profile.value.phone || ''
}

async function save() {
  error.value = ''
  try {
    await updateProfile({ ...form })
    await load()
    alert('保存成功')
  } catch (e) {
    error.value = e.message
  }
}

onMounted(load)
</script>

<style scoped>
.page-title { margin-bottom: 20px; }
.avatar {
  width: 64px; height: 64px; border-radius: 50%; background: #2563eb; color: #fff;
  font-size: 28px; display: flex; align-items: center; justify-content: center; margin-bottom: 20px;
}
.form-item { margin-bottom: 16px; max-width: 360px; }
.form-item label { display: block; font-size: 13px; color: #6b7280; margin-bottom: 6px; }
.form-item input { width: 100%; padding: 9px 12px; border: 1px solid #d1d5db; border-radius: 6px; }
.form-item input:disabled { background: #f3f4f6; color: #9ca3af; }
.error { color: #dc2626; font-size: 13px; }
</style>
