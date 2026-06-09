<template>
  <div class="user-info">
    
    <!-- 用户信息展示 -->
    <div v-if="userInfo && !loading && !error" class="info-container">
      <div class="user-info-title">
        <h2>用户详细信息</h2>
      </div>
      <div class="info-section">
        <div class="info-item">
          <label>用户ID:</label>
          <span>{{ userInfo.userId }}</span>
        </div>
        <div class="info-item">
          <label>用户名:</label>
          <span>{{ userInfo.userName }}</span>
        </div>
        <div class="info-item">
          <label>用户类型:</label>
          <span>{{ userInfo.userType === 1 ? '管理员' : '客户' }}</span>
        </div>
        <div class="info-item">
          <label>加入日期:</label>
          <span>{{ formatDate(userInfo.enrollDate) }}</span>
        </div>
      </div>
      
      <div class="info-section">
        <div class="info-item">
          <label>电话号码:</label>
          <span>{{ userInfo.telephone || '未填写' }}</span>
        </div>
        <div class="info-item">
          <label>邮箱地址:</label>
          <span>{{ userInfo.email || '未填写' }}</span>
        </div>
      </div>

    <div class="info-section full-width-section">
      <div class="info-item">
        <label>联系地址:</label>
        <span>{{ userInfo.address || '未填写' }}</span>
      </div>
      <div class="info-item">
        <label>备注信息:</label>
        <span>{{ userInfo.remark || '无备注' }}</span>
      </div>
    </div>
      
      <button class="refresh-button" @click="fetchUserInfo">
        <i class="fa fa-refresh"></i> 刷新信息
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { request } from '../utils/request';
import type { UserInfo } from '../types/index';

// 状态定义
const userInfo = ref<UserInfo | null>(null);
const loading = ref<boolean>(true);
const error = ref<string | null>(null);

// 格式化日期
const formatDate = (dateString: string): string => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  });
};

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    loading.value = true;
    error.value = null;
    const savedUser = localStorage.getItem("app_user");
    if(savedUser){
      const parsedUser = JSON.parse(savedUser);
      const userId = parsedUser.userId;

      // 调用后端接口获取用户信息（注意：不需要加 /api 前缀）
      const url = '/user/getUserById?userId=' + userId
      const response = await request.get(url);
      
      if (response.code === 0 && response.data) {
        userInfo.value = response.data;
      } else {
        error.value = '获取用户信息失败：' + (response.message || '未知错误');
      }
    }
    
  } catch (err) {
    console.error('获取用户信息出错:', err);
    error.value = '网络错误，请稍后重试';
  } finally {
    loading.value = false;
  }
};

// 组件挂载时获取用户信息
onMounted(() => {
  fetchUserInfo();
});
</script>

<style scoped>
.user-info {
  position:relative;
  max-width: 100%; 
  margin: -40px 0;
  padding: 0 3px; 
}
.user-info h2 {
  color: #333;
  margin-bottom: 6px;
  border-bottom: 2px solid #eee;
  padding-bottom: 3px;
}

.user-info-title {
  display: block; 
  margin: 0 0 1.5rem 0; 
}

.user-info h2 {
  color: #333;
  margin-bottom: 0.5rem; 
  border-bottom: 2px solid #eee;
  padding-bottom: 0.5rem;
  white-space: nowrap; 
  overflow: hidden;
  text-overflow: ellipsis;
}

.loading, .error {
  text-align: center;
  padding: 2rem;
  font-size: 1.1rem;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.loading {
  color: #666;
}

.error {
  color: #e74c3c;
}

.info-container {
  background-color: #fff;
  border-radius: 8px;
  padding: 1.5rem;
}
.info-section {
  margin-bottom: 8px;
  display: flex;
  flex-wrap: wrap;
  gap: 3px; 
}

.full-width-section .info-item {
  width: 100%; 
}

.full-width-section .info-item {
  margin-bottom: 10px; 
}
.full-width-section .info-item:last-child {
  margin-bottom: 0; 
}

.info-item {
  margin-bottom: 5px;
  display: flex;
  align-items: flex-start;
  padding: 4px 0;
  border-bottom: 1px dashed #f0f0f0;
  width: calc((100% - 5px) / 2); 
}

.info-item:last-child {
  border-bottom: none;
}

.info-item label {
  width: 120px;
  color: #666;
  font-weight: 500;
  flex-shrink: 0;
}

.info-item span {
  color: #333;
  flex: 1;
  word-break: break-word;
  line-height: 1.5;
}

.full-width {
  flex-direction: column;
}

.full-width label {
  margin-bottom: 0.5rem;
}

.refresh-button {
  background-color: #42b983;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  transition: background-color 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}

.refresh-button:hover {
  background-color: #359e6d;
}

@media (max-width: 768px) {
  .info-item {
    flex-direction: column;
  }
  
  .info-item label {
    width: auto;
    margin-bottom: 0.3rem;
  }
}
</style>
