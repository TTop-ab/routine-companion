<template>
  <div class="password-change">
    <h2>修改密码</h2>
    
    <form class="password-form">
      <div class="form-group">
        <label for="oldPassword">旧密码</label>
        <input 
          type="password" 
          id="oldPassword" 
          v-model="oldPassword" 
          placeholder="请输入旧密码"
        >
        <p v-if="errors.oldPassword" class="error-message">{{ errors.oldPassword }}</p>
      </div>
      
      <div class="form-group">
        <label for="newPassword">新密码</label>
        <input 
          type="password" 
          id="newPassword" 
          v-model="newPassword" 
          placeholder="请输入新密码"
        >
        <p v-if="errors.newPassword" class="error-message">{{ errors.newPassword }}</p>
      </div>
      
      <div class="form-group">
        <label for="confirmPassword">确认新密码</label>
        <input 
          type="password" 
          id="confirmPassword" 
          v-model="confirmPassword" 
          placeholder="请再次输入新密码"
        >
        <p v-if="errors.confirmPassword" class="error-message">{{ errors.confirmPassword }}</p>
      </div>
      
      <button type="button" class="submit-btn" @click="handleSubmit">修改密码</button>
    </form>
  </div>
</template>

<script setup lang="ts">
import { ref, computed,reactive } from 'vue';
import { request } from '../utils/request'; 
import type { ResponseData } from '../types/api';

const oldPassword = ref('');
const newPassword = ref('');
const confirmPassword = ref('');

const loading = ref<boolean>(true);
const error = ref<string | null>(null);

const errors = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
});

const passwordMismatch = computed(() => {
  return newPassword.value !== confirmPassword.value && confirmPassword.value !== '';
});


const validateForm = () => {
  let isValid = true;
  
  // 验证旧密码
  if (!oldPassword.value.trim()) {
    errors.oldPassword = '旧密码不能为空';
    isValid = false;
  } else {
    errors.oldPassword = '';
  }
  
  // 验证新密码
  if (!newPassword.value.trim()) {
    errors.newPassword = '新密码不能为空';
    isValid = false;
  } else {
    errors.newPassword = '';
  }
  
  // 验证确认密码
  if (!confirmPassword.value.trim()) {
    errors.confirmPassword = '确认密码不能为空';
    isValid = false;
  } else if (newPassword.value.trim() && newPassword.value !== confirmPassword.value) {
    errors.confirmPassword = '两次输入的密码不一致';
    isValid = false;
  } else {
    errors.confirmPassword = '';
  }
  
  return isValid;
};

const handleSubmit = async() => {
  if (validateForm()) {

    try {
      loading.value = true;
      error.value = null;

      const savedUser = localStorage.getItem("app_user");
      if(savedUser){

        const parsedUser = JSON.parse(savedUser);
        const userId = parsedUser.userId;

        const params = {
          userId: userId,
          oldPwd: oldPassword.value,
          newPwd: newPassword.value
        }

        // 调用后端接口修改密码
        const response = await request.post<ResponseData>('/user/updatePwd', params);
        
        if (response.code === 0) {
          // userInfo.value = response.data;
          alert("成功修改用户密码！")
        } else {
          error.value = '修改用户密码失败：' + (response.message || '未知错误');
          alert(error.value);
        }
      }
      

    } catch (err) {
      console.error('修改用户密码出错:', err);
      error.value = '网络错误，请稍后重试';
    } finally {
      loading.value = false;
    }
  }
};
</script>

<style scoped>
/* .password-change {
  max-width: 500px;
  margin: 2rem auto;
  padding: 0 1rem;
}

.password-change h2 {
  color: #333;
  margin-bottom: 1.5rem;
  text-align: center;
} */

.password-change {
  max-width: 500px;
  margin: 2rem 0; /* 移除自动居中，改为左对齐 */
  padding: 0 1rem;
}

.password-change h2 {
  color: #333;
  margin-bottom: 1.5rem;
  text-align: left; /* 标题左对齐 */
}

.password-form {
  background-color: #f8f9fa;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.form-group {
  margin-bottom: 0.5rem;
}

.form-group label {
  display: block;
  color: #666;
  margin-bottom: 0.5rem;
  font-size: 0.95rem;
}

.form-group input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  box-sizing: border-box;
}

.form-group input:focus {
  outline: none;
  border-color: #666;
}

.error-message {
  color: #f44336;
  font-size: 0.9rem;
  margin: 0.5rem 0 0 0;
}

.submit-btn {
  padding: 0.75rem 2rem; /* 调整按钮宽度为自适应内容 */
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
  cursor: pointer;
  transition: background-color 0.3s;
}

.submit-btn:hover {
  background-color: #555;
}
</style>