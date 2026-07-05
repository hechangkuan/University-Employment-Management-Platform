<template>
  <div class="layout-default">
    <header class="default-header">
      <div class="header-inner">
        <div class="logo-area" @click="router.push('/')">
          <el-icon :size="28" color="#2d8cf0"><School /></el-icon>
          <span class="logo-text">Campus Recruitment</span>
        </div>
        <nav class="nav-links">
          <router-link to="/positions" class="nav-link">
            <el-icon><Search /></el-icon> Positions
          </router-link>
          <router-link to="/job-fairs" class="nav-link">
            <el-icon><Promotion /></el-icon> Job Fairs
          </router-link>
          <router-link to="/announcements" class="nav-link">
            <el-icon><Bell /></el-icon> Announcements
          </router-link>
        </nav>
        <div class="header-actions">
          <template v-if="authStore.isLoggedIn">
            <el-dropdown trigger="click">
              <span class="user-info">
                <el-avatar :size="32" :src="authStore.userInfo?.avatar" />
                <span class="username">{{ authStore.userInfo?.realName || authStore.userInfo?.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="goToDashboard">
                    <el-icon><Odometer /></el-icon> Dashboard
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon> Logout
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" size="small" @click="router.push('/login')">Login</el-button>
            <el-button size="small" @click="router.push('/register')">Register</el-button>
          </template>
        </div>
      </div>
    </header>
    <main class="default-main">
      <router-view />
    </main>
    <footer class="default-footer">
      <div class="footer-inner">
        <p>&copy; {{ currentYear }} Campus Recruitment Platform. All rights reserved.</p>
        <p class="footer-links">
          <a href="#">About Us</a>
          <a href="#">Contact</a>
          <a href="#">Privacy Policy</a>
          <a href="#">Terms of Service</a>
        </p>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const currentYear = new Date().getFullYear()

function goToDashboard() {
  if (authStore.isStudent) {
    router.push('/student/dashboard')
  } else if (authStore.isEnterprise) {
    router.push('/enterprise/dashboard')
  } else if (authStore.isAdmin) {
    router.push('/admin/dashboard')
  }
}

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped lang="scss">
.layout-default {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.default-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  border-bottom: 1px solid var(--border-color);
  box-shadow: var(--shadow-sm);
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 24px;
  gap: 40px;
}

.logo-area {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  flex-shrink: 0;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  white-space: nowrap;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 16px;
  color: var(--text-regular);
  font-size: 14px;
  border-radius: 6px;
  transition: all var(--transition-fast);

  &:hover {
    color: var(--primary-color);
    background: var(--bg-color);
  }

  &.router-link-exact-active {
    color: var(--primary-color);
    background: rgba(45, 140, 240, 0.08);
    font-weight: 600;
  }
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;

  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    padding: 4px 8px;
    border-radius: 6px;
    transition: background var(--transition-fast);

    &:hover {
      background: var(--bg-color);
    }

    .username {
      font-size: 14px;
      color: var(--text-primary);
    }
  }
}

.default-main {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 24px;
}

.default-footer {
  background: #fff;
  border-top: 1px solid var(--border-color);
  padding: 24px 0;
  margin-top: auto;
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: var(--text-secondary);
  font-size: 13px;
}

.footer-links {
  display: flex;
  gap: 16px;

  a {
    color: var(--text-secondary);

    &:hover {
      color: var(--primary-color);
    }
  }
}
</style>
