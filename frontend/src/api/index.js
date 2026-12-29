import request from './request'

// ---------- 认证 ----------
export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)
export const getProfile = () => request.get('/user/profile')
export const updateProfile = (data) => request.put('/user/profile', data)

// ---------- 分类 / 商品 ----------
export const getCategories = () => request.get('/category/list')
export const getGoodsPage = (params) => request.get('/goods/page', { params })
export const getGoodsDetail = (id) => request.get(`/goods/${id}`)

// ---------- 购物车 ----------
export const getCartList = () => request.get('/cart/list')
export const addCart = (data) => request.post('/cart/add', data)
export const updateCart = (id, data) => request.put(`/cart/${id}`, data)
export const deleteCart = (id) => request.delete(`/cart/${id}`)

// ---------- 地址 ----------
export const getAddressList = () => request.get('/address/list')
export const addAddress = (data) => request.post('/address', data)
export const updateAddress = (id, data) => request.put(`/address/${id}`, data)
export const deleteAddress = (id) => request.delete(`/address/${id}`)

// ---------- 订单 ----------
export const createOrder = (data) => request.post('/order/create', data)
export const getMyOrders = (params) => request.get('/order/page', { params })
export const getOrderDetail = (id) => request.get(`/order/${id}`)
export const payOrder = (id) => request.post(`/order/${id}/pay`)
export const cancelOrder = (id) => request.post(`/order/${id}/cancel`)

// ---------- 后台：商品 ----------
export const adminGoodsPage = (params) => request.get('/admin/goods/page', { params })
export const adminGoodsDetail = (id) => request.get(`/admin/goods/${id}`)
export const adminSaveGoods = (data) =>
  data.goodsId ? request.put('/admin/goods', data) : request.post('/admin/goods', data)
export const adminDeleteGoods = (id) => request.delete(`/admin/goods/${id}`)

// ---------- 后台：分类 ----------
export const adminCategoryList = () => request.get('/admin/category/list')
export const adminSaveCategory = (data) =>
  data.categoryId ? request.put('/admin/category', data) : request.post('/admin/category', data)
export const adminDeleteCategory = (id) => request.delete(`/admin/category/${id}`)

// ---------- 后台：订单 ----------
export const adminOrderPage = (params) => request.get('/admin/order/page', { params })
export const adminOrderDetail = (id) => request.get(`/admin/order/${id}`)
export const adminUpdateOrderStatus = (id, status) =>
  request.put(`/admin/order/${id}/status`, { status })
