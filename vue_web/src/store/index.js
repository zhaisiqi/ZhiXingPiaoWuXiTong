import { createStore } from 'vuex'

export default createStore({
  state: {
    member: JSON.parse(sessionStorage.getItem('member')) || {}
  },
  getters: {
  },
  mutations: {
    setMember(state,member){
      state.member = member
    }
  },
  actions: {
  },
  modules: {
  }
})
