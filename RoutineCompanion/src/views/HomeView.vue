<template>
  <div class="home-container">
    <!-- 顶部欢迎区域 -->
    <header class="header">
      <div class="system-name">日程安排系统</div> 
      <img 
        src="../assets/images/welcome.png" 
        alt="欢迎图片" 
        class="welcome-image"
      />
      <div class="user-info">
        <span>欢迎您！ ,  {{ currentUser?.userName }}</span>
        <button @click="handleLogout" class="logout-button">退出登录</button>
      </div>
    </header>
    
    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 左侧导航区 -->
      <aside class="sidebar">
        <nav class="menu">
          <ul>
            <li 
              v-for="item in filteredMenuItems" 
              :key="item.id"
              @click="navigateTo(item.path)"
              :class="{ 'active': isActive(item.path) }"
              class="menu-item"
            >
              {{ item.name }}
            </li>
          </ul>
        </nav>
      </aside>
      
      <!-- 右侧展示区 -->
      <main class="content-area">
        <RouterView> </RouterView>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import { useRouter, useRoute,RouterView } from 'vue-router';
import { auth } from '../utils/auth';
import type { MenuItem, User } from '../types';
import { userApi } from '../api/user';

// 获取当前用户信息
const currentUser = computed<User | null>(() => auth.getCurrentUser());

// 菜单数据
const menuItems: MenuItem[] = [
  { id: '1', name: '个人资料', path: '/profile' },
  { id: '2', name: '修改密码', path: '/updatePassword' },
  { id: '3', name: '用户信息管理', path: '/userInfoManage' },
  { id: '4', name: '字典数据管理', path: '/dictionaryManage' },
  { id: '5', name: '任务管理', path: '/taskManage' },
  { id: '6', name: '工作计划管理', path: '/workPlanManage' },
  { id: '7', name: '任务完成情况统计', path: '/taskExeStatistic' },
  { id: '8', name: '工作计划完成情况统计', path: '/workPlanExeStatistic' }
];

// 根据用户类型过滤菜单（仅当userType=1时显示"用户信息管理"）
const filteredMenuItems = computed<MenuItem[]>(() => {
  const user = currentUser.value;
  // 如果用户不存在或userType不等于1，则过滤掉用户信息管理菜单
  if (!user || user.userType !== '1') {
    return menuItems.filter(item => item.id !== '3');
  }
  // 否则显示所有菜单
  return menuItems;
});

const router = useRouter();
const route = useRoute();

// 导航到指定路径
const navigateTo = (path: string) => {
  router.push(path);
};

// 检查当前路径是否激活
const isActive = (path: string) => {
  return route.path === path;
};

// 处理退出登录
const handleLogout = () => {
  auth.logout();
  userApi.logout();
  router.push('/login');
};
</script>

<style scoped>
.home-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

/* 顶部区域 */
.header {
  height: 110px;
  position: relative;
  overflow: hidden;
}

.system-name {
  position: absolute;
  left: 20px; 
  top: 50%; 
  transform: translateY(-50%);
  font-family: "SimHei", "黑体", sans-serif; 
  font-size: 2.5rem; 
  color: #ffffff; 
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.5); 
  z-index: 10; 
}


.welcome-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-info {
  position: absolute;
  right: 20px;
  top: 40px;
  color: white;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  gap: 1rem;
}

.logout-button {
  background-color: rgba(255, 255, 255, 0.2);
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.logout-button:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

/* 主内容区域 */
.main-content {
  display: flex;
  flex: 1;
}

/* 左侧导航区 */
.sidebar {
  width: 220px;
  background-color: #f8f9fa;
  border-right: 1px solid #e9ecef;
}

.menu ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.menu-item {
  padding: 1rem 1.5rem;
  cursor: pointer;
  transition: all 0.2s;
  border-left: 3px solid transparent;
}

.menu-item:hover {
  background-color: #e9ecef;
}

.menu-item.active {
  background-color: #e3f2fd;
  border-left-color: #2196f3;
  color: #2196f3;
  font-weight: 500;
}

/* 右侧展示区 */
.content-area {
  flex: 1;
  padding: 0.5rem;
  overflow-y: auto;
  background-color: #fff;
}
</style>
