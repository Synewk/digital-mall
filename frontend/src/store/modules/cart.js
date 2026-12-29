import { getCartList } from '../../api'

export default {
  namespaced: true,
  state: {
    count: 0,
    items: []
  },
  mutations: {
    SET_ITEMS(state, items) {
      state.items = items
      state.count = items.reduce((sum, item) => sum + item.quantity, 0)
    },
    CLEAR(state) {
      state.items = []
      state.count = 0
    }
  },
  actions: {
    async refresh({ commit, rootState }) {
      if (!rootState.user.token) {
        commit('CLEAR')
        return
      }
      try {
        const list = await getCartList()
        commit('SET_ITEMS', list || [])
      } catch (e) {
        commit('CLEAR')
      }
    },
    clear({ commit }) {
      commit('CLEAR')
    }
  }
}
