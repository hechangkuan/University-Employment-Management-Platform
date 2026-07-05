<template>
  <div class="login-container">
    <div class="login-card">
      <!-- Header -->
      <div class="login-header">
        <div class="logo-area">
          <el-icon :size="48" color="#409eff"><School /></el-icon>
        </div>
        <h1 class="title">University Employment Management Platform</h1>
        <p class="subtitle">Welcome back, please sign in to your account</p>
      </div>

      <!-- Login Tab -->
      <el-tabs v-model="activeTab" class="login-tabs" stretch>
        <el-tab-pane label="Password Login" name="password">
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-position="top"
            size="large"
            @keyup.enter="handleLogin"
          >
            <el-form-item prop="username">
              <el-input
                v-model="passwordForm.username"
                placeholder="Username"
                :prefix-icon="User"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="passwordForm.password"
                type="password"
                placeholder="Password"
                :prefix-icon="Lock"
                show-password
              />
            </el-form-item>
            <el-form-item>
              <div class="form-options">
                <el-checkbox v-model="rememberMe">Remember me</el-checkbox>
                <router-link to="/auth/forgot-password" class="forgot-link">
                  Forgot Password?
                </router-link>
              </div>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="SMS Login" name="sms">
          <el-form
            ref="smsFormRef"
            :model="smsForm"
            :rules="smsRules"
            label-position="top"
            size="large"
            @keyup.enter="handleLogin"
          >
            <el-form-item prop="phone">
              <el-input
                v-model="smsForm.phone"
                placeholder="Phone Number"
                :prefix-icon="Iphone"
                maxlength="11"
              />
            </el-form-item>
            <el-form-item prop="code">
              <div class="code-row">
                <el-input
                  v-model="smsForm.code"
                  placeholder="Verification Code"
                  :prefix-icon="Key"
                  maxlength="6"
                />
                <el-button
                  type="primary"
                  :disabled="smsCodeCountdown > 0 || !isValidPhone(smsForm.phone)"
                  class="code-btn"
                  @click="handleSendSmsCode"
                >
                  {{ smsCodeCountdown > 0 ? `${smsCodeCountdown}s` : 'Send Code' }}
                </el-button>
              </div>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <!-- Submit Button -->
      <el-button
        type="primary"
        size="large"
        class="submit-btn"
        :loading="submitting"
        :disabled="submitting"
        @click="handleLogin"
      >
        {{ submitting ? 'Signing in...' : 'Sign In' }}
      </el-button>

      <!-- Register Link -->
      <div class="register-link">
        <span>Don&apos;t have an account? </span>
        <router-link to="/auth/register">Register here</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Iphone, Key, School } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

import { useAuthStore } from '@/stores/auth'
import { sendCaptcha } from '@/api/auth'
import type { LoginData } from '@/api/auth'

const router = useRouter()
const authStore = useAuthStore()

// --- Tab ---
const activeTab = ref<'password' | 'sms'>('password')

// --- Password Form ---
const passwordFormRef = ref<FormInstance>()
const passwordForm = reactive<LoginData>({
  username: '',
  password: ''
})

const passwordRules: FormRules = {
  username: [
    { required: true, message: 'Please enter your username', trigger: 'blur' },
    { min: 3, max: 50, message: 'Username must be 3-50 characters', trigger: 'blur' }
  ],
  password: [
    { required: true, message: 'Please enter your password', trigger: 'blur' },
    { min: 6, max: 50, message: 'Password must be 6-50 characters', trigger: 'blur' }
  ]
}

// --- SMS Form ---
const smsFormRef = ref<FormInstance>()
const smsForm = reactive({
  phone: '',
  code: ''
})

const validatePhone = (_rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('Please enter your phone number'))
  } else if (!/^1\d{10}$/.test(value)) {
    callback(new Error('Please enter a valid 11-digit phone number'))
  } else {
    callback()
  }
}

const smsRules: FormRules = {
  phone: [
    { required: true, message: 'Please enter your phone number', trigger: 'blur' },
    { validator: validatePhone, trigger: 'blur' }
  ],
  code: [
    { required: true, message: 'Please enter the verification code', trigger: 'blur' },
    { len: 6, message: 'Verification code must be 6 digits', trigger: 'blur' }
  ]
}

// --- SMS Code Countdown ---
const smsCodeCountdown = ref(0)
let smsTimer: ReturnType<typeof setInterval> | null = null

const isValidPhone = (phone: string): boolean => /^1\d{10}$/.test(phone)

const handleSendSmsCode = async () => {
  if (smsCodeCountdown.value > 0) return
  try {
    await sendCaptcha(smsForm.phone)
    ElMessage.success('Verification code sent to your phone')
    smsCodeCountdown.value = 60
    smsTimer = setInterval(() => {
      smsCodeCountdown.value--
      if (smsCodeCountdown.value <= 0) {
        if (smsTimer) clearInterval(smsTimer)
        smsTimer = null
      }
    }, 1000)
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to send verification code')
  }
}

// --- State ---
const rememberMe = ref(true)
const submitting = ref(false)

// --- Login ---
const handleLogin = async () => {
  if (submitting.value) return

  if (activeTab.value === 'password') {
    const valid = await passwordFormRef.value?.validate().catch(() => false)
    if (!valid) return
  } else {
    const valid = await smsFormRef.value?.validate().catch(() => false)
    if (!valid) return
  }

  submitting.value = true
  try {
    const credentials = activeTab.value === 'password'
      ? { username: passwordForm.username, password: passwordForm.password, loginType: 'password' }
      : { username: smsForm.phone, password: smsForm.code, loginType: 'sms' }

    await authStore.login(credentials)

    ElMessage.success('Login successful')

    const roleType = authStore.userInfo?.roleType
    const redirectMap: Record<number, string> = {
      1: '/student/dashboard',
      2: '/enterprise/dashboard',
      3: '/admin/dashboard',
      9: '/admin/dashboard'
    }
    const path = roleType ? redirectMap[roleType] : '/'
    router.push(path)
  } catch (err: any) {
    const msg = err?.message || 'Login failed. Please check your credentials.'
    ElMessage.error(msg)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-card {
  width: 440px;
  max-width: 100%;
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo-area {
  display: flex;
  justify-content: center;
  margin-bottom: 16px;
}

.title {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 8px 0;
  line-height: 1.4;
}

.subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.login-tabs {
  margin-bottom: 24px;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.forgot-link {
  font-size: 14px;
  color: #409eff;
  text-decoration: none;
}

.forgot-link:hover {
  color: #66b1ff;
}

.code-row {
  display: flex;
  gap: 12px;
}

.code-row .el-input {
  flex: 1;
}

.code-btn {
  flex-shrink: 0;
  width: 120px;
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 8px;
  margin-bottom: 20px;
}

.register-link {
  text-align: center;
  font-size: 14px;
  color: #909399;
}

.register-link a {
  color: #409eff;
  text-decoration: none;
  font-weight: 500;
}

.register-link a:hover {
  color: #66b1ff;
}
</style>
