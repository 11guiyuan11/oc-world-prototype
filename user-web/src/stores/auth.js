import { defineStore } from 'pinia'
import request from '@/utils/request'
import { clearAuth, getToken, setRefreshToken, setToken } from '@/utils/auth'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null,
    token: getToken() || ''
  }),
  getters: {
    isLogin: (state) => Boolean(state.token)
  },
  actions: {
    async login(payload) {
      const data = await request.post('/auth/login', payload)
      this.token = data.accessToken
      this.user = data.user
      setToken(data.accessToken)
      setRefreshToken(data.refreshToken)
      return data
    },
    async register(payload) {
      const data = await request.post('/auth/register', payload)
      this.token = data.accessToken
      this.user = data.user
      setToken(data.accessToken)
      setRefreshToken(data.refreshToken)
      return data
    },
    async fetchMe() {
      this.user = await request.get('/auth/me')
      return this.user
    },
    logout() {
      this.token = ''
      this.user = null
      clearAuth()
    }
  }
})
