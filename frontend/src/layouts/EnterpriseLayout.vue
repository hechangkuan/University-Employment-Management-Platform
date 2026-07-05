<template>
  <div class="layout-wrapper">
    <div class="layout-sidebar" :class="{ collapsed: appStore.sidebarCollapsed }">
      <div class="sidebar-header">
        <el-icon :size="28" color="#2d8cf0"><OfficeBuilding /></el-icon>
        <span v-show="!appStore.sidebarCollapsed" class="sidebar-title">Enterprise Center</span>
      </div>
      <el-menu
        :default-active="route.path"
        router
        :collapse="appStore.sidebarCollapsed"
        background-color="#fff"
        text-color="var(--text-regular)"
        active-text-color="var(--primary-color)"
      >
        <el-menu-item index="/enterprise/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>Dashboard</template>
        </el-menu-item>
        <el-menu-item index="/enterprise/profile">
          <el-icon><Setting /></el-icon>
          <template #title>Company Profile</template>
        </el-menu-item>
        <el-menu-item index="/enterprise/positions">
          <el-icon><List /></el-icon>
          <template #title>Positions</template>
        </el-menu-item>
        <el-menu-item index="/enterprise/applications">
          <el-icon><DocumentChecked /></el-icon>
          <template #title>Applications</template>
        </el-menu-item>
        <el-menu-item index="/enterprise/interviews">
          <el-icon><Calendar /></el-icon>
          <template #title>Interviews</template>
        </el-menu-item>
        <el-menu-item index="/enterprise/offers">
          <el-icon><Tickets /></el-icon>
          <template #title>Offers</template>
        </el-menu-item>
        <el-menu-item index="/enterprise/recruit-plans">
          <el-icon><TrendCharts /></el-icon>
          <template #title>Recruit Plans</template>
        </el-menu-item>
        <el-menu-item index="/enterprise/offer-templates">
          <el-icon><CopyDocument /></el-icon>
          <template #title>Offer Templates</template>
        </el-menu-item>
        <el-menu-item index="/enterprise/cooperations">
          <el-icon><Connection /></el-icon>
          <template #title>Cooperations</template>
        </el-menu-item>
        <el-menu-item index="/enterprise/job-fairs">
          <el-icon><Promotion /></el-icon>
          <template #title>Job Fairs</template>
        </el-menu-item>
      </el-menu>
    </div>

    <div class="layout-main" :class="{ expanded: appStore.sidebarCollapsed }">
      <header class="layout-header">
        <div class="header-left">
          <el-button text @click="appStore.toggleSidebar">
            <el-icon :size="20">
              <Fold v-if="!appStore.sidebarCollapsed" />
              <Expand v-else />
            </el-icon>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/enterprise/dashboard' }">Home</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta?.title">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-badge :value="appStore.unreadCount" :hidden="appStore.unreadCount === 0" class="notification-badge">
            <el-button text @click="showNotifications = !showNotifications">
              <el-icon :size="20"><Bell /></el-icon>
            </el-button>
          </el-badge>
          <el-dropdown trigger="click">
            <span class="user-info">
              <el-avatar :size="32" :src="authStore.userInfo?.avatar" />
              <span class="username">{{ authStore.userInfo?.realName || authStore.userInfo?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/enterprise/dashboard')">
                  <el-icon><Odometer /></el-icon>Dashboard
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>Logout
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content-area">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>

    <el-drawer
      v-model="showNotifications"
      title="Notifications"
      size="360px"
    >
      <div class="notification-list">
        <div v-for="item in appStore.notifications" :key="item.id" class="notification-item" :class="{ unread: !item.isRead }" @click="handleReadNotification(item.id)">
          <div class="notification-header">
            <span class="notification-title">{{ item.title }}</span>
            <el-tag v-if="!item.isRead" size="small" type="danger" effect="dark">New</el-tag>
          </div>
          <p class="notification-content">{{ item.content }}</p>
          <span class="notification-time">{{ item.createdAt }}</span>
        </div>
        <el-empty v-if="appStore.notifications.length === 0" description="No notifications" />
      </div>
      <template #footer>
        <el-button text type="primary" @click="appStore.readAllNotifications()" :disabled="appStore.unreadCount === 0">
          Mark all as read
        </el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useAppStore } from '@/stores/app'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const appStore = useAppStore()
const showNotifications = ref(false)

onMounted(async () => {
  await appStore.fetchUnreadCount()
  await appStore.fetchNotifications()
})

function handleReadNotification(id: number) {
  appStore.readNotification(id)
}

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped lang="scss">
.layout-wrapper {
  display: flex;
  min-height: 100vh;
}

.layout-sidebar {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: var(--sidebar-width);
  background: #fff;
  border-right: 1px solid var(--border-color);
  z-index: 100;
  transition: width var(--transition-normal);
  overflow-y: auto;
  overflow-x: hidden;

  &.collapsed {
    width: var(--sidebar-collapsed-width);
  }
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-bottom: 1px solid var(--border-color);
  padding: 0 12px;
}

.sidebar-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
  white-space: nowrap;
}

.el-menu {
  border-right: none;
}

.layout-header {
  position: sticky;
  top: 0;
  z-index: 99;
  height: var(--header-height);
  background: #fff;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--content-padding);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;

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

.notification-badge {
  :deep(.el-badge__content) {
    top: 8px;
    right: 4px;
  }
}

.layout-main {
  flex: 1;
  margin-left: var(--sidebar-width);
  transition: margin-left var(--transition-normal);

  &.expanded {
    margin-left: var(--sidebar-collapsed-width);
  }
}

.content-area {
  padding: var(--content-padding);
  min-height: calc(100vh - var(--header-height));
  background: var(--bg-color);
}

.notification-list {
  .notification-item {
    padding: 12px 16px;
    border-bottom: 1px solid var(--border-light);
    cursor: pointer;
    transition: background var(--transition-fast);

    &:hover {
      background: var(--bg-color);
    }

    &.unread {
      background: rgba(45, 140, 240, 0.04);
    }

    .notification-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 4px;
    }

    .notification-title {
      font-weight: 600;
      font-size: 14px;
      color: var(--text-primary);
    }

    .notification-content {
      font-size: 13px;
      color: var(--text-secondary);
      margin-bottom: 4px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }

    .notification-time {
      font-size: 12px;
      color: var(--text-disabled);
    }
  }
}
</style>
