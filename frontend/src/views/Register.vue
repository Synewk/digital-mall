<template>
  <div class="auth-page">
    <div class="auth-card card">
      <h2 class="title">用户注册</h2>
      <div class="form-item">
        <label>用户名</label>
        <input v-model="form.username" placeholder="3-20 位用户名" />
      </div>
      <div class="form-item">
        <label>密码</label>
        <input v-model="form.password" type="password" placeholder="至少 6 位" />
      </div>
      <div class="form-item">
        <label>昵称（选填）</label>
        <input v-model="form.nickname" placeholder="展示名称" />
      </div>
      <div class="form-item">
        <label>手机号（选填）</label>
        <input v-model="form.phone" placeholder="用于收货联系" />
      </div>
      <p class="error" v-if="error">{{ error }}</p>
      <button class="btn submit" :disabled="loading" @click="submit">
        {{ loading ? '注册中...' : '注 册' }}
      </button>
      <div class="tips">
        已有账号？<router-link to="/login">去登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api'

const router = useRouter()
const form = reactive({ username: '', password: '', nickname: '', phone: '' })
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  if (!form.username || !form.password) {
    error.value = '用户名和密码不能为空'
    return
  }
  if (form.password.length < 6) {
    error.value = '密码至少 6 位'
    return
  }
  loading.value = true
  try {
    await register({ ...form })
    router.push('/login')
  } catch (e) {
    error.value = e.message || '注册失败'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #dbeafe, #f5f6f8);
}
.auth-card { width: 380px; }
.title { text-align: center; margin-bottom: 22px; }
.error { color: #dc2626; font-size: 13px; margin-bottom: 12px; }
.submit { width: 100%; padding: 11px; }
.tips { margin-top: 14px; text-align: center; color: #6b7280; font-size: 13px; }
.tips a { color: #2563eb; }
</style>
