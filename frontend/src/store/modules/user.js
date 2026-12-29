import { login as loginApi, getProfile } from '../../api'

const TOKEN_KEY = 'mall_token'
const USER_KEY = 'mall_user'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY)) || null
  } catch (e) {
    return null
  }
}

export default {
  namespaced: true,
  state: {
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: readUser()
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      localStorage.setItem(TOKEN_KEY, token)
    },
    SET_USER(state, user) {
      state.user = user
      localStorage.setItem(USER_KEY, JSON.stringify(user))
    },
    CLEAR(state) {
      state.token = ''
      state.user = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  },
  actions: {
    async login({ commit }, payload) {
      const data = await loginApi(payload)
      commit('SET_TOKEN', data.token)
      commit('SET_USER', {
        userId: data.userId,
        username: data.username,
        nickname: data.nickname,
        role: data.role
      })
      return data
    },
    async fetchProfile({ commit }) {
      const user = await getProfile()
      commit('SET_USER', user)
      return user
    },
    logout({ commit }) {
      commit('CLEAR')
    }
  },
  getters: {
    isLogin: (state) => !!state.token,
    isAdmin: (state) => state.user && state.user.role === 'ADMIN',
    nickname: (state) => (state.user ? state.user.nickname || state.user.username : '')
  }
}
