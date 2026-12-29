import { createRouter, createWebHistory } from 'vue-router'
import store from '../store'

const routes = [
  {
    path: '/',
    component: () => import('../layouts/FrontLayout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('../views/Home.vue') },
      { path: 'goods', name: 'goods-list', component: () => import('../views/GoodsList.vue') },
      { path: 'goods/:id', name: 'goods-detail', component: () => import('../views/GoodsDetail.vue') },
      { path: 'cart', name: 'cart', component: () => import('../views/Cart.vue'), meta: { auth: true } },
      { path: 'checkout', name: 'checkout', component: () => import('../views/Checkout.vue'), meta: { auth: true } },
      { path: 'orders', name: 'orders', component: () => import('../views/Orders.vue'), meta: { auth: true } },
      { path: 'orders/:id', name: 'order-detail', component: () => import('../views/OrderDetail.vue'), meta: { auth: true } },
      { path: 'address', name: 'address', component: () => import('../views/Address.vue'), meta: { auth: true } },
      { path: 'profile', name: 'profile', component: () => import('../views/Profile.vue'), meta: { auth: true } }
    ]
  },
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  { path: '/register', name: 'register', component: () => import('../views/Register.vue') },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { auth: true, admin: true },
    children: [
      { path: '', redirect: '/admin/goods' },
      { path: 'goods', name: 'admin-goods', component: () => import('../views/admin/AdminGoods.vue') },
      { path: 'category', name: 'admin-category', component: () => import('../views/admin/AdminCategory.vue') },
      { path: 'orders', name: 'admin-orders', component: () => import('../views/admin/AdminOrders.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  if (to.meta.auth && !store.getters['user/isLogin']) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  if (to.meta.admin && !store.getters['user/isAdmin']) {
    next('/')
    return
  }
  next()
})

export default router
