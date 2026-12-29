<template>
  <div class="admin">
    <aside class="sidebar">
      <div class="brand">商城后台</div>
      <nav>
        <router-link to="/admin/goods">商品管理</router-link>
        <router-link to="/admin/category">分类管理</router-link>
        <router-link to="/admin/orders">订单管理</router-link>
      </nav>
      <div class="side-bottom">
        <router-link to="/">返回前台</router-link>
        <button @click="logout">退出登录</button>
      </div>
    </aside>
    <section class="content">
      <router-view />
    </section>
  </div>
</template>

<script setup>
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'

const store = useStore()
const router = useRouter()

function logout() {
  store.dispatch('user/logout')
  router.push('/login')
}
</script>

<style scoped>
.admin { display: flex; min-height: 100vh; }
.sidebar {
  width: 210px;
  background: #111827;
  color: #d1d5db;
  display: flex;
  flex-direction: column;
}
.brand {
  padding: 22px 20px;
  font-size: 18px;
  font-weight: 700;
  color: #fff;
}
.sidebar nav { flex: 1; display: flex; flex-direction: column; }
.sidebar nav a {
  padding: 13px 20px;
  color: #d1d5db;
}
.sidebar nav a.router-link-active {
  background: #2563eb;
  color: #fff;
}
.side-bottom { padding: 16px 20px; display: flex; flex-direction: column; gap: 10px; }
.side-bottom a, .side-bottom button {
  color: #9ca3af;
  background: none;
  text-align: left;
  font-size: 13px;
  padding: 0;
}
.content { flex: 1; padding: 24px; background: #f5f6f8; }
</style>
