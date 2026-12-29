<template>
  <div class="auth-page">
    <div class="auth-card card">
      <h2 class="title">用户登录</h2>
      <div class="form-item">
        <label>用户名</label>
        <input v-model="form.username" placeholder="请输入用户名" @keyup.enter="submit" />
      </div>
      <div class="form-item">
        <label>密码</label>
        <input v-model="form.password" type="password" placeholder="请输入密码" @keyup.enter="submit" />
      </div>
      <p class="error" v-if="error">{{ error }}</p>
      <button class="btn submit" :disabled="loading" @click="submit">
        {{ loading ? '登录中...' : '登 录' }}
      </button>
      <div class="tips">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>
      <div class="demo">
        测试账号：user / user123（普通用户）<br />
        admin / admin123（管理员）
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'

const store = useStore()
const router = useRouter()
const route = useRoute()

const form = reactive({ username: '', password: '' })
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  if (!form.username || !form.password) {
    error.value = '请输入用户名和密码'
    return
  }
  loading.value = true
  try {
    const data = await store.dispatch('user/login', { ...form })
    await store.dispatch('cart/refresh')
    const redirect = route.query.redirect
    if (redirect) {
      router.push(redirect)
    } else if (data.role === 'ADMIN') {
      router.push('/admin/goods')
    } else {
      router.push('/')
    }
  } catch (e) {
    error.value = e.message || '登录失败'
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
.demo {
  margin-top: 18px;
  padding: 10px 12px;
  background: #f9fafb;
  border-radius: 6px;
  color: #6b7280;
  font-size: 12px;
  line-height: 1.8;
}
</style>
