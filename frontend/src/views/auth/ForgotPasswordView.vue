<template>
  <div class="forgot-container">
    <div class="forgot-card">
      <!-- Header -->
      <div class="forgot-header">
        <el-icon :size="48" color="#409eff"><School /></el-icon>
        <h1 class="title">Reset Password</h1>
        <p class="subtitle">Follow the steps below to reset your password</p>
      </div>

      <!-- Stepper -->
      <el-steps
        :active="currentStep"
        align-center
        finish-status="success"
        class="forgot-steps"
      >
        <el-step title="Verify Phone" description="Enter your phone number" />
        <el-step title="Reset Password" description="Set a new password" />
        <el-step title="Complete" description="Password reset successfully" />
      </el-steps>

      <!-- Step 1: Phone Verification -->
      <div v-if="currentStep === 0" class="step-content">
        <el-form
          ref="step1FormRef"
          :model="step1Form"
          :rules="step1Rules"
          label-position="top"
          size="large"
        >
          <el-form-item label="Phone Number" prop="phone">
            <el-input
              v-model="step1Form.phone"
              placeholder="Enter your registered phone number"
              :prefix-icon="Iphone"
              maxlength="11"
            />
          </el-form-item>
          <el-form-item label="Verification Code" prop="code">
            <div class="code-row">
              <el-input
                v-model="step1Form.code"
                placeholder="Enter verification code"
                :prefix-icon="Key"
                maxlength="6"
              />
              <el-button
                type="primary"
                :disabled="smsCodeCountdown > 0 || !isValidPhone(step1Form.phone)"
                class="code-btn"
                @click="handleSendSmsCode"
              >
                {{ smsCodeCountdown > 0 ? `${smsCodeCountdown}s` : 'Send Code' }}
              </el-button>
            </div>
          </el-form-item>
        </el-form>
      </div>

      <!-- Step 2: New Password -->
      <div v-if="currentStep === 1" class="step-content">
        <el-form
          ref="step2FormRef"
          :model="step2Form"
          :rules="step2Rules"
          label-position="top"
          size="large"
        >
          <el-form-item label="Verification Code" prop="code">
            <el-input
              v-model="step2Form.code"
              placeholder="Enter the verification code"
              :prefix-icon="Key"
              maxlength="6"
            />
          </el-form-item>
          <el-form-item label="New Password" prop="newPassword">
            <el-input
              v-model="step2Form.newPassword"
              type="password"
              placeholder="Enter your new password"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-form-item label="Confirm New Password" prop="confirmPassword">
            <el-input
              v-model="step2Form.confirmPassword"
              type="password"
              placeholder="Confirm your new password"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>
        </el-form>
      </div>

      <!-- Step 3: Success -->
      <div v-if="currentStep === 2" class="step-content step-success">
        <el-icon :size="72" color="#67c23a" class="success-icon">
          <CircleCheckFilled />
        </el-icon>
        <h2 class="success-title">Password Reset Complete</h2>
        <p class="success-desc">
          Your password has been successfully reset. You can now sign in with your new password.
        </p>
      </div>

      <!-- Navigation Buttons -->
      <div class="step-actions">
        <el-button
          v-if="currentStep > 0 && currentStep < 2"
          size="large"
          @click="handlePrev"
        >
          Previous
        </el-button>

        <el-button
          v-if="currentStep < 1"
          type="primary"
          size="large"
          :loading="step1Submitting"
          :disabled="step1Submitting"
          class="next-btn"
          @click="handleNextStep1"
        >
          Next
        </el-button>

        <el-button
          v-if="currentStep === 1"
          type="primary"
          size="large"
          :loading="step2Submitting"
          :disabled="step2Submitting"
          class="next-btn"
          @click="handleSubmitReset"
        >
          Reset Password
        </el-button>

        <el-button
          v-if="currentStep === 2"
          type="primary"
          size="large"
          class="next-btn"
          @click="goToLogin"
        >
          Back to Sign In
        </el-button>
      </div>

      <!-- Back to login link (before completion) -->
      <div v-if="currentStep < 2" class="back-link">
        <router-link to="/auth/login">
          <el-icon><ArrowLeft /></el-icon> Back to Sign In
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  School, Iphone, Key, Lock, CircleCheckFilled, ArrowLeft
} from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

import { forgotPassword } from '@/api/auth'

const router = useRouter()

// --- Steps ---
const currentStep = ref(0)

// --- Step 1 Form ---
const step1FormRef = ref<FormInstance>()
const step1Form = reactive({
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

const step1Rules: FormRules = {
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
    await sendCaptcha(step1Form.phone)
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

// --- Step 1 Next ---
const step1Submitting = ref(false)

const handleNextStep1 = async () => {
  const valid = await step1FormRef.value?.validate().catch(() => false)
  if (!valid) return

  step1Submitting.value = true
  try {
    // Carry the phone number forward
    step2Form.phone = step1Form.phone
    // Pre-fill code for convenience
    step2Form.code = step1Form.code
    currentStep.value = 1
  } finally {
    step1Submitting.value = false
  }
}

// --- Step 2 Form ---
const step2FormRef = ref<FormInstance>()
const step2Form = reactive({
  phone: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (_rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('Please confirm your new password'))
  } else if (value !== step2Form.newPassword) {
    callback(new Error('Passwords do not match'))
  } else {
    callback()
  }
}

const step2Rules: FormRules = {
  code: [
    { required: true, message: 'Please enter the verification code', trigger: 'blur' },
    { len: 6, message: 'Verification code must be 6 digits', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: 'Please enter a new password', trigger: 'blur' },
    { min: 6, max: 50, message: 'Password must be 6-50 characters', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: 'Please confirm your new password', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// --- Step 2 Submit ---
const step2Submitting = ref(false)

const handleSubmitReset = async () => {
  const valid = await step2FormRef.value?.validate().catch(() => false)
  if (!valid) return

  step2Submitting.value = true
  try {
    await forgotPassword({
      phone: step2Form.phone,
      code: step2Form.code,
      newPassword: step2Form.newPassword
    })
    ElMessage.success('Password reset successful')
    currentStep.value = 2
  } catch (err: any) {
    const msg = err?.message || 'Failed to reset password. Please try again.'
    ElMessage.error(msg)
  } finally {
    step2Submitting.value = false
  }
}

// --- Navigation ---
const handlePrev = () => {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

const goToLogin = () => {
  router.push('/auth/login')
}
</script>

<style scoped>
.forgot-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.forgot-card {
  width: 520px;
  max-width: 100%;
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.forgot-header {
  text-align: center;
  margin-bottom: 32px;
}

.title {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  margin: 12px 0 8px 0;
}

.subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.forgot-steps {
  margin-bottom: 36px;
}

.step-content {
  min-height: 220px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.step-success {
  align-items: center;
  text-align: center;
  padding: 20px 0;
}

.success-icon {
  margin-bottom: 16px;
}

.success-title {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 12px 0;
}

.success-desc {
  font-size: 14px;
  color: #606266;
  margin: 0;
  line-height: 1.6;
  max-width: 360px;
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
  width: 130px;
}

.step-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 28px;
}

.next-btn {
  min-width: 160px;
  height: 44px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 8px;
}

.back-link {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
}

.back-link a {
  color: #909399;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.back-link a:hover {
  color: #409eff;
}
</style>
