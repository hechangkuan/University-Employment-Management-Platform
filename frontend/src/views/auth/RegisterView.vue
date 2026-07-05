<template>
  <div class="register-container">
    <div class="register-card">
      <!-- Header -->
      <div class="register-header">
        <el-icon :size="48" color="#409eff"><School /></el-icon>
        <h1 class="title">Create Your Account</h1>
        <p class="subtitle">Join the University Employment Management Platform</p>
      </div>

      <!-- Tab: Student / Enterprise -->
      <el-tabs v-model="activeRole" class="role-tabs" stretch @tab-change="handleRoleChange">
        <el-tab-pane label="Student Registration" name="student" />
        <el-tab-pane label="Enterprise Registration" name="enterprise" />
      </el-tabs>

      <!-- Registration Form -->
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-position="top"
        size="large"
        @keyup.enter="handleRegister"
      >
        <!-- Shared Fields -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Username" prop="username">
              <el-input
                v-model="form.username"
                placeholder="Enter username"
                :prefix-icon="User"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Real Name" prop="realName">
              <el-input
                v-model="form.realName"
                placeholder="Enter real name"
                :prefix-icon="UserFilled"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Password" prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="Enter password"
                :prefix-icon="Lock"
                show-password
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Confirm Password" prop="confirmPassword">
              <el-input
                v-model="form.confirmPassword"
                type="password"
                placeholder="Confirm password"
                :prefix-icon="Lock"
                show-password
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Phone" prop="phone">
              <el-input
                v-model="form.phone"
                placeholder="Enter phone number"
                :prefix-icon="Iphone"
                maxlength="11"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Email" prop="email">
              <el-input
                v-model="form.email"
                placeholder="Enter email address"
                :prefix-icon="Message"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- Verification Code -->
        <el-form-item label="Verification Code" prop="smsCode">
          <div class="code-row">
            <el-input
              v-model="form.smsCode"
              placeholder="Enter verification code"
              :prefix-icon="Key"
              maxlength="6"
            />
            <el-button
              type="primary"
              :disabled="smsCodeCountdown > 0 || !isValidPhone(form.phone)"
              class="code-btn"
              @click="handleSendSmsCode"
            >
              {{ smsCodeCountdown > 0 ? `${smsCodeCountdown}s` : 'Send Code' }}
            </el-button>
          </div>
        </el-form-item>

        <!-- Student-specific Fields -->
        <template v-if="activeRole === 'student'">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="Student No." prop="studentNo">
                <el-input
                  v-model="form.studentNo"
                  placeholder="Enter student number"
                  :prefix-icon="Document"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="College" prop="collegeId">
                <el-select v-model="form.collegeId" placeholder="Select college" class="full-width" filterable :loading="loadingColleges">
                  <el-option
                    v-for="college in collegeOptions"
                    :key="college.id"
                    :label="college.name"
                    :value="college.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="Major" prop="majorId">
                <el-select v-model="form.majorId" placeholder="Select major" class="full-width" filterable>
                  <el-option
                    v-for="major in filteredMajorOptions"
                    :key="major.id"
                    :label="major.name"
                    :value="major.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="Grade" prop="grade">
                <el-select v-model="form.grade" placeholder="Select grade" class="full-width">
                  <el-option label="Freshman" value="Freshman" />
                  <el-option label="Sophomore" value="Sophomore" />
                  <el-option label="Junior" value="Junior" />
                  <el-option label="Senior" value="Senior" />
                  <el-option label="Graduate 1" value="Graduate 1" />
                  <el-option label="Graduate 2" value="Graduate 2" />
                  <el-option label="Graduate 3" value="Graduate 3" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="Enrollment Year" prop="enrollmentYear">
                <el-select v-model="form.enrollmentYear" placeholder="Select year" class="full-width">
                  <el-option v-for="year in [2022, 2023, 2024, 2025, 2026]" :key="year" :label="`${year}`" :value="year" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </template>

        <!-- Enterprise-specific Fields -->
        <template v-if="activeRole === 'enterprise'">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="Company Name" prop="companyName">
                <el-input
                  v-model="form.companyName"
                  placeholder="Enter company name"
                  :prefix-icon="OfficeBuilding"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="Credit Code" prop="creditCode">
                <el-input
                  v-model="form.creditCode"
                  placeholder="Enter unified social credit code"
                  :prefix-icon="DocumentChecked"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="Contact Name" prop="contactName">
                <el-input
                  v-model="form.contactName"
                  placeholder="Enter contact person name"
                  :prefix-icon="UserFilled"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="Contact Phone" prop="contactPhone">
                <el-input
                  v-model="form.contactPhone"
                  placeholder="Enter contact phone"
                  :prefix-icon="Iphone"
                  maxlength="11"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="Business License (URL)" prop="licenseUrl">
            <el-input
              v-model="form.licenseUrl"
              placeholder="Enter business license image URL"
              :prefix-icon="Picture"
            />
          </el-form-item>
        </template>

        <!-- Agreement -->
        <el-form-item prop="agreed">
          <el-checkbox v-model="form.agreed">
            <span>I have read and agree to the </span>
            <el-link type="primary" :underline="false">Terms of Service</el-link>
            <span> and </span>
            <el-link type="primary" :underline="false">Privacy Policy</el-link>
          </el-checkbox>
        </el-form-item>

        <!-- Submit -->
        <el-button
          type="primary"
          size="large"
          class="submit-btn"
          :loading="submitting"
          :disabled="submitting"
          @click="handleRegister"
        >
          {{ submitting ? 'Registering...' : 'Register' }}
        </el-button>
      </el-form>

      <!-- Login Link -->
      <div class="login-link">
        <span>Already have an account? </span>
        <router-link to="/auth/login">Sign in</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  School, User, UserFilled, Lock, Iphone, Message,
  Key, Document, OfficeBuilding, DocumentChecked, Picture
} from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

import { register, sendCaptcha } from '@/api/auth'
import type { RegisterData } from '@/api/auth'
import request from '@/utils/request'

const router = useRouter()

// --- Role Tab ---
const activeRole = ref<'student' | 'enterprise'>('student')

interface College {
  id: number
  name: string
  code: string
}

interface Major {
  id: number
  collegeId: number
  name: string
  code: string
}

interface RegisterForm {
  username: string
  password: string
  confirmPassword: string
  userType: 'student' | 'enterprise'
  realName: string
  phone: string
  email: string
  smsCode: string
  agreed: boolean
  studentNo: string
  collegeId: number | null
  majorId: number | null
  grade: string
  enrollmentYear: number | null
  companyName: string
  creditCode: string
  contactName: string
  contactPhone: string
  licenseUrl: string
}

// --- Form ---
const formRef = ref<FormInstance>()
const form = reactive<RegisterForm>({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  phone: '',
  email: '',
  smsCode: '',
  agreed: false,
  userType: 'student',
  // Student
  studentNo: '',
  collegeId: null,
  majorId: null,
  grade: '',
  enrollmentYear: null,
  // Enterprise
  companyName: '',
  creditCode: '',
  contactName: '',
  contactPhone: '',
  licenseUrl: ''
})

// --- Dynamic College/Major Data ---
const collegeOptions = ref<College[]>([])
const majorOptions = ref<Major[]>([])
const loadingColleges = ref(false)

// Fetch colleges from API
async function fetchColleges() {
  loadingColleges.value = true
  try {
    const res = await request.get('/colleges')
    collegeOptions.value = res.data || []
  } catch {
    collegeOptions.value = []
  } finally {
    loadingColleges.value = false
  }
}

// Fetch majors when college changes
async function fetchMajors(collegeId: number) {
  if (!collegeId) {
    majorOptions.value = []
    return
  }
  try {
    const res = await request.get('/majors', { params: { collegeId } })
    majorOptions.value = res.data || []
  } catch {
    majorOptions.value = []
  }
}

// Watch college selection to load majors
watch(() => form.collegeId, (newVal) => {
  form.majorId = null // reset major when college changes
  if (newVal) {
    fetchMajors(newVal)
  } else {
    majorOptions.value = []
  }
})

const filteredMajorOptions = computed(() => {
  return majorOptions.value
})

// --- Validation Rules ---
const validatePhone = (_rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('Please enter your phone number'))
  } else if (!/^1\d{10}$/.test(value)) {
    callback(new Error('Please enter a valid 11-digit phone number'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (_rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('Please confirm your password'))
  } else if (value !== form.password) {
    callback(new Error('Passwords do not match'))
  } else {
    callback()
  }
}

const formRules: FormRules = {
  username: [
    { required: true, message: 'Please enter a username', trigger: 'blur' },
    { min: 3, max: 50, message: 'Username must be 3-50 characters', trigger: 'blur' }
  ],
  password: [
    { required: true, message: 'Please enter a password', trigger: 'blur' },
    { min: 6, max: 50, message: 'Password must be 6-50 characters', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: 'Please confirm your password', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [
    { required: true, message: 'Please enter your real name', trigger: 'blur' },
    { min: 2, max: 30, message: 'Real name must be 2-30 characters', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: 'Please enter your phone number', trigger: 'blur' },
    { validator: validatePhone, trigger: 'blur' }
  ],
  email: [
    { required: true, message: 'Please enter your email address', trigger: 'blur' },
    { type: 'email', message: 'Please enter a valid email address', trigger: 'blur' }
  ],
  smsCode: [
    { required: true, message: 'Please enter the verification code', trigger: 'blur' },
    { len: 6, message: 'Verification code must be 6 digits', trigger: 'blur' }
  ],
  studentNo: [
    { required: true, message: 'Please enter your student number', trigger: 'blur' }
  ],
  collegeId: [
    { required: true, message: 'Please select your college', trigger: 'change', type: 'number' }
  ],
  majorId: [
    { required: true, message: 'Please select your major', trigger: 'change', type: 'number' }
  ],
  grade: [
    { required: true, message: 'Please select your grade', trigger: 'change' }
  ],
  enrollmentYear: [
    { required: true, message: 'Please select your enrollment year', trigger: 'change', type: 'number' }
  ],
  companyName: [
    { required: true, message: 'Please enter the company name', trigger: 'blur' }
  ],
  creditCode: [
    { required: true, message: 'Please enter the credit code', trigger: 'blur' }
  ],
  contactName: [
    { required: true, message: 'Please enter the contact name', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: 'Please enter the contact phone', trigger: 'blur' },
    { validator: validatePhone, trigger: 'blur' }
  ],
  licenseUrl: [
    { required: true, message: 'Please enter the license URL', trigger: 'blur' }
  ],
  agreed: [
    {
      validator: (_rule: any, value: boolean, callback: any) => {
        if (!value) {
          callback(new Error('You must agree to the Terms of Service and Privacy Policy'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ]
}

// --- SMS Code ---
const smsCodeCountdown = ref(0)
let smsTimer: ReturnType<typeof setInterval> | null = null

const isValidPhone = (phone: string): boolean => /^1\d{10}$/.test(phone)

const handleSendSmsCode = async () => {
  if (smsCodeCountdown.value > 0) return
  try {
    await sendCaptcha(form.phone, 'register')
    ElMessage.success('Verification code sent')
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

// --- Tab Change ---
const handleRoleChange = () => {
  form.userType = activeRole.value === 'student' ? 'student' : 'enterprise'
  // Clear enterprise fields when switching to student, and vice versa
  if (activeRole.value === 'student') {
    form.companyName = ''
    form.creditCode = ''
    form.contactName = ''
    form.contactPhone = ''
    form.licenseUrl = ''
  } else {
    form.studentNo = ''
    form.collegeId = null
    form.majorId = null
    form.grade = ''
    form.enrollmentYear = null
  }
  formRef.value?.clearValidate()
}

// --- Submit ---
const submitting = ref(false)

const handleRegister = async () => {
  if (submitting.value) return
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload: RegisterData = {
      username: form.username,
      password: form.password,
      confirmPassword: form.confirmPassword,
      userType: form.userType,
      realName: form.realName,
      phone: form.phone,
      email: form.email
    }

    if (activeRole.value === 'student') {
      payload.studentNo = form.studentNo
      payload.grade = form.grade
      payload.collegeId = form.collegeId!
      payload.majorId = form.majorId!
      payload.enrollmentYear = form.enrollmentYear!
    } else {
      payload.companyName = form.companyName
      payload.creditCode = form.creditCode
      payload.contactName = form.contactName
      payload.contactPhone = form.contactPhone
      payload.licenseUrl = form.licenseUrl
    }

    await register(payload)
    ElMessage.success('Registration successful! Please sign in.')
    router.push('/auth/login')
  } catch (err: any) {
    const msg = err?.message || 'Registration failed. Please try again.'
    ElMessage.error(msg)
  } finally {
    submitting.value = false
  }
}

// Init
onMounted(() => {
  fetchColleges()
})
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 20px;
}

.register-card {
  width: 640px;
  max-width: 100%;
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.register-header {
  text-align: center;
  margin-bottom: 28px;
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

.role-tabs {
  margin-bottom: 24px;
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

.full-width {
  width: 100%;
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 8px;
  margin-top: 8px;
}

.login-link {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #909399;
}

.login-link a {
  color: #409eff;
  text-decoration: none;
  font-weight: 500;
}

.login-link a:hover {
  color: #66b1ff;
}
</style>
