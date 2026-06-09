<template>
  <div class="login-container">
    <div class="login-card">
      <div class="system-name">日程安排系统</div>

      <h2 class="login-title">系统登录</h2>
      <form class="login-form">
        <div class="form-group">
          <label for="userId">用户名</label>
          <input
            type="text"
            id="userId"
            v-model.trim="userId"
            required
            placeholder="请输入用户名"
            class="form-input"
          />
        </div>
        <div class="form-group">
          <label for="password">密码</label>
          <input
            type="password"
            id="password"
            v-model.trim="password"
            required
            placeholder="请输入密码"
            class="form-input"
          />
        </div>
        <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>

          <!-- 登录和注册按钮，同等大小 -->
          <div class="flex space-x-3 mt-6">
            <button
              type="submit" 
              class="login-button" :disabled="isLoading" @click="handleLogin"
            >
              登录
            </button>
            <button
              type="button"
              class="register-button" @click="navigateToRegister"
            >
              注册
            </button>
          </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref,reactive } from 'vue';
import { useRouter } from 'vue-router';
import { auth } from '../utils/auth';
import { useUserStore } from '../store/modules/user';
import type { LoginParams } from '../types/api';
import { ElMessage } from 'element-plus';

// 状态管理
const userStore = useUserStore();

const userId = ref('');
const password = ref('');
const errorMessage = ref('');
const isLoading = ref(false);
const router = useRouter();

const navigateToRegister = () => {
  router.push('/register');
};

// 表单数据
const loginForm = reactive<LoginParams>({
  userId: '',
  password: ''
});

const handleLogin = async () => {
  errorMessage.value = '';
  
  // 简单验证
  if (!userId.value) {
    errorMessage.value = '请输入用户名';
    return;
  }
  
  if (!password.value) {
    errorMessage.value = '请输入密码';
    return;
  }
  
  try {
    isLoading.value = true;

    const response = await userStore.login({
      userId: userId.value,
      password: password.value
    });
    
    if (response.code == 0) {
      auth.saveUserToStorage(userId.value, response.data.userName,response.data.userType);
      router.push('/workPlanManage');
    } else {
      errorMessage.value = response.message;
      ElMessage.error(errorMessage.value);
    }
  } catch (error) {
    errorMessage.value = '登录过程中发生错误，请重试';
    console.error('Login error:', error);
  } finally {
    isLoading.value = false;
  }
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.login-card {
  width: 100%;
  max-width: 400px;
  padding: 2rem;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.login-title {
  text-align: center;
  margin-bottom: 1.5rem;
  color: #333;
}

.form-group {
  margin-bottom: 1rem;
}

label {
  display: block;
  margin-bottom: 0.5rem;
  color: #666;
  font-weight: 500;
}

.form-input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  transition: border-color 0.2s;
}

.form-input:focus {
  outline: none;
  border-color: #42b983;
}

.error-message {
  color: #ff4444;
  margin-bottom: 1rem;
  text-align: center;
  padding: 0.5rem;
  border-radius: 4px;
  background-color: #fff5f5;
}

.register-button{
    width: 45%;
  padding: 0.75rem;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
  margin-left: 33px;
}

/* 系统名称样式 */
.system-name {
  text-align: center;
  font-size: 2rem;
  font-weight: bold;
  color: #333;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid #eee;
}

.login-button {
  width: 45%;
  padding: 0.75rem;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.login-button:hover:not(:disabled) {
  background-color: #359e6d;
}

.login-button:disabled {
  background-color: #b2dba1;
  cursor: not-allowed;
}
</style>
