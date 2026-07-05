import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as apiLogin } from '@/api/auth'
import type { LoginData } from '@/api/auth'
import { getToken, setToken, removeToken, getRefreshToken, setRefreshToken, removeRefreshToken, getUserInfo as getStoredUserInfo, setUserInfo, removeUserInfo } from '@/utils/auth'
import type { UserInfo } from '@/utils/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string>(getToken() || '')
  const refreshToken = ref<string>(getRefreshToken() || '')
  const userInfo = ref<UserInfo | null>(getStoredUserInfo())

  const isLoggedIn = computed(() => !!token.value)
  const isStudent = computed(() => userInfo.value?.roleType === 1)
  const isEnterprise = computed(() => userInfo.value?.roleType === 2)
  const isAdmin = computed(() => userInfo.value?.roleType === 3 || userInfo.value?.roleType === 9)

  async function login(credentials: LoginData) {
    const res = await apiLogin(credentials)
    const data = res.data || res

    token.value = data.accessToken || data.token
    refreshToken.value = data.refreshToken || ''
    userInfo.value = data.userInfo || {
      userId: data.userId,
      username: data.username,
      realName: data.realName,
      roleType: data.roleType,
      avatar: data.avatar
    }

    setToken(token.value)
    if (refreshToken.value) {
      setRefreshToken(refreshToken.value)
    }
    if (userInfo.value) {
      setUserInfo(userInfo.value)
    }

    return data
  }

  function logout() {
    token.value = ''
    refreshToken.value = ''
    userInfo.value = null
    removeToken()
    removeRefreshToken()
    removeUserInfo()
  }

  async function getProfile() {
    try {
      const { getUserProfile } = await import('@/api/user')
      const res = await getUserProfile()
      const data = res.data || res
      userInfo.value = {
        userId: data.userId || data.id,
        username: data.username,
        realName: data.realName || data.realName,
        roleType: data.roleType,
        avatar: data.avatar
      }
      setUserInfo(userInfo.value)
      return data
    } catch (error) {
      return null
    }
  }

  return {
    token,
    refreshToken,
    userInfo,
    isLoggedIn,
    isStudent,
    isEnterprise,
    isAdmin,
    login,
    logout,
    getProfile
  }
})
