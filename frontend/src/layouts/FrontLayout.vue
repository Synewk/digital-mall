<template>
  <div class="front">
    <header class="header">
      <div class="container header-inner">
        <router-link to="/" class="logo">数码商城</router-link>
        <nav class="nav">
          <router-link to="/">首页</router-link>
          <router-link to="/goods">全部商品</router-link>
          <router-link to="/orders" v-if="isLogin">我的订单</router-link>
          <router-link to="/address" v-if="isLogin">收货地址</router-link>
        </nav>
        <div class="right">
          <router-link to="/cart" class="cart-link">
            🛒 购物车
            <span class="badge" v-if="cartCount > 0">{{ cartCount }}</span>
          </router-link>
          <template v-if="isLogin">
            <span class="username">{{ nickname }}</span>
            <router-link v-if="isAdmin" to="/admin" class="admin-link">后台管理</router-link>
            <button class="link-btn" @click="logout">退出</button>
          </template>
          <template v-else>
            <router-link to="/login" class="link-btn">登录</router-link>
            <router-link to="/register" class="link-btn">注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="container main">
      <router-view />
    </main>

    <footer class="footer">
      <div class="container">数码电商商城课程实验 · 仅用于教学演示</div>
    </footer>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'

const store = useStore()
const router = useRouter()

const isLogin = computed(() => store.getters['user/isLogin'])
const isAdmin = computed(() => store.getters['user/isAdmin'])
const nickname = computed(() => store.getters['user/nickname'])
const cartCount = computed(() => store.state.cart.count)

onMounted(() => {
  if (isLogin.value) {
    store.dispatch('cart/refresh')
  }
})

function logout() {
  store.dispatch('user/logout')
  store.dispatch('cart/clear')
  router.push('/')
}
</script>

<style scoped>
.front { min-height: 100vh; display: flex; flex-direction: column; }
.header {
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
  position: sticky;
  top: 0;
  z-index: 100;
}
.header-inner {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 28px;
}
.logo { font-size: 20px; font-weight: 700; color: #2563eb; }
.nav { display: flex; gap: 20px; flex: 1; }
.nav a { color: #4b5563; }
.nav a.router-link-active { color: #2563eb; font-weight: 600; }
.right { display: flex; align-items: center; gap: 14px; }
.cart-link { position: relative; color: #4b5563; }
.badge {
  position: absolute;
  top: -8px;
  right: -14px;
  background: #ef4444;
  color: #fff;
  border-radius: 10px;
  font-size: 11px;
  padding: 1px 6px;
}
.username { color: #374151; }
.admin-link { color: #2563eb; }
.link-btn { background: none; color: #2563eb; font-size: 14px; padding: 0; }
.main { flex: 1; padding: 24px 0 40px; }
.footer {
  background: #fff;
  border-top: 1px solid #e5e7eb;
  color: #9ca3af;
  text-align: center;
  padding: 20px 0;
  font-size: 12px;
}
</style>
