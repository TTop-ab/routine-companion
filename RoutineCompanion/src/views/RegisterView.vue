<template>
  <div class="register-container">
    <div class="register-card">
      <h2 class="register-title">用户注册</h2>
      
      <form @submit.prevent="handleSubmit" class="register-form">
        <!-- 第一行：用户ID和用户名 -->
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="userId" class="form-label">
                用户ID <span class="required">*</span>
              </label>
              <input
                type="text"
                id="userId"
                v-model="form.userId"
                :class="{'invalid': errors.userId}"
                placeholder="请输入用户ID"
                class="form-input"
              >
            </div>
            <span class="error-message">{{ errors.userId }}</span>
          </div>
          
          <div class="form-group">
            <div class="inline-group">
              <label for="userName" class="form-label">
                用户名 <span class="required">*</span>
              </label>
              <input
                type="text"
                id="userName"
                v-model="form.userName"
                :class="{'invalid': errors.userName}"
                placeholder="请输入用户名"
                class="form-input"
              >
            </div>
            <span class="error-message">{{ errors.userName }}</span>
          </div>
        </div>
        
        <!-- 第二行：密码和确认密码 -->
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="password" class="form-label">
                密码 <span class="required">*</span>
              </label>
              <input
                type="password"
                id="password"
                v-model="form.password"
                :class="{'invalid': errors.password}"
                placeholder="请输入密码"
                class="form-input"
              >
            </div>
            <span class="error-message">{{ errors.password }}</span>
          </div>
          
          <div class="form-group">
            <div class="inline-group">
              <label for="confirmedPassword" class="form-label">
                确认密码 <span class="required">*</span>
              </label>
              <input
                type="password"
                id="confirmedPassword"
                v-model="form.confirmedPassword"
                :class="{'invalid': errors.confirmedPassword}"
                placeholder="请确认密码"
                class="form-input"
              >
            </div>
            <span class="error-message">{{ errors.confirmedPassword }}</span>
          </div>
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="enrollDate" class="form-label">
                注册日期 <span class="required">*</span>
              </label>
              <div class="date-picker">
                <el-date-picker
                  v-model="form.enrollDate" 
                  type="date"
                  placeholder="选择注册日期"
                  :clearable="false" 
                  :prefix-icon="Calendar"
                  :clear-icon="CircleClose" 
                  @change="handleDateChange"
                  class="date-picker__inner" 
                />
              </div>
            </div>
            <span class="error-message">{{ errors.enrollDate }}</span>
          </div>
          
          <div class="form-group">
            <div class="inline-group">
              <label for="userType" class="form-label">
                用户类型 <span class="required">*</span>
              </label>
              <select
                id="userType"
                v-model="form.userType"
                :class="{'invalid': errors.userType, 'form-input' : true}"
              >
                <option value="">请选择用户类型</option>
                <!-- <option value="1">管理员</option> -->
                <option value="2">客户</option>
              </select>
            </div>
            <span class="error-message">{{ errors.userType }}</span>
          </div>
        </div>
        
        <!-- 第四行：联系电话和电子邮箱 -->
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="telephone" class="form-label">
                联系电话 <span class="required">*</span>
              </label>
              <input
                type="tel"
                id="telephone"
                v-model="form.telephone"
                :class="{'invalid': errors.telephone}"
                placeholder="请输入联系电话"
                class="form-input"
              >
            </div>
            <span class="error-message">{{ errors.telephone }}</span>
          </div>
          
          <div class="form-group">
            <div class="inline-group">
              <label for="email" class="form-label">
                电子邮箱 <span class="required">*</span>
              </label>
              <input
                type="email"
                id="email"
                v-model="form.email"
                :class="{'invalid': errors.email}"
                placeholder="请输入电子邮箱"
                class="form-input"
              >
            </div>
            <span class="error-message">{{ errors.email }}</span>
          </div>
        </div>
        
        <!-- 联系地址（单独成行） -->
        <div class="form-group full-width">
          <div class="inline-group full-width-group">
            <label for="address" class="form-label">联系地址</label>
              <input
                type="text"
                id="address"
                v-model="form.address"
                :class="{'invalid': errors.address}"
                placeholder="请输入联系地址"
                class="form-address"
              >
          </div>
        </div>
        
        <!-- 备注（单独成行） -->
        <div class="form-group full-width">
          <div class="inline-group full-width-group">
            <label for="remark" class="form-label">备注</label>
            <textarea
              id="remark"
              v-model="form.remark"
              rows="2"
              placeholder="请输入备注信息"
              class="form-textarea"
            ></textarea>
          </div>
        </div>
        
        <!-- 按钮区域 -->
        <div class="form-actions">
          <button type="button" class="btn cancel-btn" @click="handleCancel">取消</button>
          <button type="submit" class="btn submit-btn">注册</button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';

import { ElDatePicker } from 'element-plus';

import { request } from '../utils/request'; 
import type { ResponseData } from '../types/api';

const loading = ref<boolean>(true);
const error = ref<string | null>(null);

// 定义表单数据类型
interface RegisterForm {
  userId: string;
  userName: string;
  password: string;
  confirmedPassword: string;
  enrollDate: string;
  userType: string;
  telephone: string;
  email: string;
  address: string;
  remark: string;
}

// 定义错误信息类型
interface FormErrors {
  userId?: string;
  userName?: string;
  password?: string;
  confirmedPassword?: string;
  enrollDate?: string;
  userType?: string;
  telephone?: string;
  email?: string;
  address?: string;
}


// 表单数据
const form = ref<RegisterForm>({
  userId: '',
  userName: '',
  password: '',
  confirmedPassword: '',
  enrollDate: new Date().toISOString().split('T')[0], // 初始值为今天
  userType: '',
  telephone: '',
  email: '',
  address: '',
  remark: ''
});

// 错误信息
const errors = ref<FormErrors>({});

// 路由实例
const router = useRouter();

const handleDateChange = (date: string | null) => {
  if (date) {
    console.log('选中的注册日期:', date);
    form.value.enrollDate = date; // 确保表单值同步
  } else {
    console.log('已清空注册日期');
    form.value.enrollDate = ''; // 清空时同步表单值
  }
};


// 表单验证
const validateForm = (): boolean => {
  const newErrors: FormErrors = {};
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  const phoneRegex = /^1[3-9]\d{9}$/;
  
  // 用户ID验证
  if (!form.value.userId.trim()) {
    newErrors.userId = '用户ID不能为空';
  }
  
  // 用户名验证
  if (!form.value.userName.trim()) {
    newErrors.userName = '用户名不能为空';
  }
  
  // 密码验证
  if (!form.value.password) {
    newErrors.password = '密码不能为空';
  } else if (form.value.password.length < 2) {
    newErrors.password = '密码长度不能少于2位';
  }
  
  // 确认密码验证
  if (!form.value.confirmedPassword) {
    newErrors.confirmedPassword = '请确认密码';
  } else if (form.value.confirmedPassword !== form.value.password) {
    newErrors.confirmedPassword = '两次输入的密码不一致';
  }
  
  // 注册日期验证
  if (!form.value.enrollDate) {
    newErrors.enrollDate = '请选择注册日期';
  }
  
  // 用户类型验证
  if (!form.value.userType) {
    newErrors.userType = '请选择用户类型';
  }
  
  // 联系电话验证
  if (!form.value.telephone) {
    newErrors.telephone = '联系电话不能为空';
  } else if (!phoneRegex.test(form.value.telephone)) {
    newErrors.telephone = '请输入有效的手机号码';
  }
  
  // 电子邮箱验证
  if (!form.value.email) {
    newErrors.email = '电子邮箱不能为空';
  } else if (!emailRegex.test(form.value.email)) {
    newErrors.email = '请输入有效的电子邮箱地址';
  }
  
  // 更新错误信息
  errors.value = newErrors;
  
  // 返回验证结果
  return Object.keys(newErrors).length === 0;
};

// 处理表单提交
const handleSubmit = async() => {
  if (validateForm()) {
    // 验证通过，处理注册逻辑
    console.log('注册信息:', form.value);

    try {
      loading.value = true;
      error.value = null;

      const params = {
        userId: form.value.userId,
        userName: form.value.userName,
        password: form.value.password,
        enrollDate: form.value.enrollDate,
        userType: form.value.userType,
        telephone: form.value.telephone,
        email: form.value.email,
        address: form.value.address,
        remark: form.value.remark
      }

      // 调用后端接口获取用户信息
      const response = await request.post<ResponseData>('/api/user/doRegister',params);
      
      if (response.code === 0) {
        // userInfo.value = response.data;
        alert("成功注册用户！")
      } else {
        error.value = '用户注册失败：' + (response.message || '未知错误');
        alert(error.value);
      }

    } catch (err) {
      console.error('注册用户出错:', err);
      error.value = '网络错误，请稍后重试';
    } finally {
      loading.value = false;
    }
    // 重置表单并返回登录页
    resetForm();
    router.push('/login');
  }
};

const resetForm = () => {
  const today = new Date().toISOString().split('T')[0];
  form.value = {
    userId: '',
    userName: '',
    password: '',
    confirmedPassword: '',
    enrollDate: today, // 重置为今天
    userType: '',
    telephone: '',
    email: '',
    address: '',
    remark: ''
  };
  errors.value = {};
};


// 处理取消（返回登录页）
const handleCancel = () => {
  router.push('/login');
};
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 20px;
}

.register-card {
  width: 100%;
  max-width: 800px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 30px;
}

.register-title {
  font-size: 24px;
  color: #333;
  text-align: center;
  margin-bottom: 30px;
  font-weight: 600;
}

.register-form {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-row {
  display: flex;
  gap: 20px;
  flex-wrap: wrap; /* 确保在小屏幕上自动换行 */
}

.form-group {
  flex: 1;
  min-width: 300px; /* 确保在小屏幕上有合适的宽度 */
}

/* 关键样式：使label和input在同一行 */
.inline-group {
  display: flex;
  align-items: center;
  gap: 10px; /* label和input之间的间距 */
}

.form-label {
  font-size: 14px;
  color: #666;
  white-space: nowrap; /* 防止label换行 */
  width: 90px; /* 固定label宽度，确保对齐 */
}

/* 输入框样式 - 适当缩小长度 */
.form-input {
  flex: 1;
  max-width: 300px; /* 限制最大宽度 */
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.3s;
}

.form-address {
  flex: 1;
  max-width: 643px; /* 限制最大宽度 */
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.3s;
}

/* 全宽项目的样式 */
.full-width {
  width: 100%;
}

.full-width-group {
  width: 100%;
}


.form-textarea {
  flex: 1;
  min-height: 60px;
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  resize: vertical;
}

.required {
  color: #ff4d4f;
  margin-left: 4px;
}

input:focus, select:focus, textarea:focus {
  outline: none;
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

input.invalid, select.invalid {
  border-color: #ff4d4f;
}


.error-message {
  color: #ff4d4f;
  font-size: 12px;
  height: 14px;
  line-height: 14px;
  margin-top: 5px;
  margin-left: 100px; /* 与label对齐 */
}

.date-picker {
  position: relative;
  flex: 1;
  max-width: 300px;
}


.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 10px;
}

.btn {
  padding: 8px 16px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  border: none;
}

.cancel-btn {
  background-color: #f5f5f5;
  color: #333;
}

.cancel-btn:hover {
  background-color: #e8e8e8;
}

.submit-btn {
  background-color: #1890ff;
  color: #fff;
}

.submit-btn:hover {
  background-color: #096dd9;
}

</style>

