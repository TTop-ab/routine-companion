<template>
  <div class="user-list-container">
    <!-- 标题栏 -->
    <div class="page-title">用户管理</div>
    
    <!-- 查询区域 -->
    <div class="query-container">

      <!-- 1. 用户ID：标签 + 输入框 组合 -->
      <div class="query-item"> 
        <label class="query-label">用户ID</label> 
        <el-input 
          v-model="queryParams.userId" 
          placeholder="请输入" 
          class="query-input"
          clearable
        ></el-input>
      </div>

      <!-- 2. 用户名：标签 + 输入框 组合 -->
      <div class="query-item"> 
        <label class="query-label">用户名</label>
        <el-input 
          v-model="queryParams.userName" 
          placeholder="请输入"  
          class="query-input"
          clearable
        ></el-input>
      </div>

      <el-button type="primary" @click="handleQuery" class="query-btn">
        <i class="el-icon-search"></i> 查询
      </el-button>
      <el-button 
        type="warning" 
        @click="handleEdit" 
        :disabled="selectedUserIds.length !== 1"
        class="edit-btn"
      >
        <i class="el-icon-edit"></i> 修改
      </el-button>
      <el-button type="danger" @click="handleDelete" :disabled="selectedUserIds.length === 0">
        <i class="el-icon-delete"></i> 删除
      </el-button>

    </div>
    
    <!-- 用户列表：修复对齐问题的关键修改 -->
    <el-table 
      :data="userList" 
      border 
      stripe 
      class="user-table"
      @selection-change="handleSelectionChange"
      row-key="userId"

    >
      <el-table-column 
        type="selection" 
        width="38"
        :reserve-selection="true"
      ></el-table-column>
      <el-table-column prop="userId" label="用户ID" width="120" align="center"></el-table-column>
      <el-table-column prop="userName" label="用户名" width="150" align="center"></el-table-column>
      <el-table-column prop="strEnrollDate" label="注册日期" width="150" align="center"></el-table-column>
      <el-table-column label="用户类型" width="120" align="center">
        <template #default="scope">
          <span>{{ scope.row.userType === '1' ? '管理员' : '客户' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="telephone" label="联系电话" width="150" align="center"></el-table-column>
      <el-table-column prop="email" label="电子邮箱" width="200" align="center"></el-table-column>
    </el-table>
    
    <!-- 分页容器 -->
    <div class="pagination-container">
      <el-button 
        @click="handlePrevPage" 
        :disabled="queryParams.pageNum <= 1"
      >
        上一页
      </el-button>
      <span class="page-info">
        第 {{ queryParams.pageNum }} 页 / 共 {{ totalPages }} 页
      </span>
      <el-button 
        @click="handleNextPage" 
        :disabled="queryParams.pageNum >= totalPages"
      >
        下一页
      </el-button>
    </div>
    
    <!-- 修改用户弹窗 -->
    <el-dialog 
      title="修改用户信息" 
      v-model="showEditDialog" 
      :width="800"
      @close="handleDialogClose"
    >
      <form @submit.prevent="handleUpdateSubmit" class="register-form">
        <!-- 第一行：用户ID和用户名 -->
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="editUserId" class="form-label">
                用户ID <span class="required">*</span>
              </label>
              <input
                type="text"
                id="editUserId"
                v-model="editForm.userId"
                :class="{'invalid': editErrors.userId}"
                class="form-input1"
                readonly
              >
            </div>
            <span class="error-message">{{ editErrors.userId }}</span>
          </div>
          
          <div class="form-group">
            <div class="inline-group">
              <label for="editUserName" class="form-label">
                用户名 <span class="required">*</span>
              </label>
              <input
                type="text"
                id="editUserName"
                v-model="editForm.userName"
                :class="{'invalid': editErrors.userName}"
                placeholder="请输入用户名"
                class="form-input1"
              >
            </div>
            <span class="error-message">{{ editErrors.userName }}</span>
          </div>
        </div>
        
        <!-- 第二行：注册日期和用户类型 -->
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="editEnrollDate" class="form-label">
                注册日期 <span class="required">*</span>
              </label>
              <div class="date-picker">
                <el-date-picker
                  v-model="editForm.enrollDate" 
                  type="date"
                  placeholder="选择注册日期"
                  :clearable="false" 
                  :prefix-icon="Calendar"
                  :clear-icon="CircleClose" 
                  @change="handleEditDateChange"
                  class="date-picker__inner" 
                />
              </div>
            </div>
            <span class="error-message">{{ editErrors.enrollDate }}</span>
          </div>
          
          <div class="form-group">
            <div class="inline-group">
              <label for="editUserType" class="form-label">
                用户类型 <span class="required">*</span>
              </label>
              <select
                id="editUserType"
                v-model="editForm.userType"
                :class="{'invalid': editErrors.userType, 'form-input' : true}"
              >
                <option value="">请选择用户类型</option>
                <option value="1">管理员</option>
                <option value="2">客户</option>
              </select>
            </div>
            <span class="error-message">{{ editErrors.userType }}</span>
          </div>
        </div>
        
        <!-- 第三行：联系电话和电子邮箱 -->
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="editTelephone" class="form-label">
                联系电话 <span class="required">*</span>
              </label>
              <input
                type="tel"
                id="editTelephone"
                v-model="editForm.telephone"
                :class="{'invalid': editErrors.telephone}"
                placeholder="请输入联系电话"
                class="form-input1"
              >
            </div>
            <span class="error-message">{{ editErrors.telephone }}</span>
          </div>
          
          <div class="form-group">
            <div class="inline-group">
              <label for="editEmail" class="form-label">
                电子邮箱 <span class="required">*</span>
              </label>
              <input
                type="email"
                id="editEmail"
                v-model="editForm.email"
                :class="{'invalid': editErrors.email}"
                placeholder="请输入电子邮箱"
                class="form-input1"
              >
            </div>
            <span class="error-message">{{ editErrors.email }}</span>
          </div>
        </div>
        
        <!-- 联系地址（单独成行） -->
        <div class="form-group full-width">
          <div class="inline-group full-width-group">
            <label for="editAddress" class="form-label">联系地址</label>
              <input
                type="text"
                id="editAddress"
                v-model="editForm.address"
                :class="{'invalid': editErrors.address}"
                placeholder="请输入联系地址"
                class="form-address"
              >
          </div>
        </div>
        
        <!-- 备注（单独成行） -->
        <div class="form-group full-width">
          <div class="inline-group full-width-group">
            <label for="editRemark" class="form-label">备注</label>
            <textarea
              id="editRemark"
              v-model="editForm.remark"
              rows="2"
              placeholder="请输入备注信息"
              class="form-textarea"
            ></textarea>
          </div>
        </div>
        
        <!-- 按钮区域 -->
        <div class="form-actions">
          <button type="button" class="btn cancel-btn" @click="showEditDialog = false">取消</button>
          <button type="submit" class="btn submit-btn">保存</button>
        </div>
      </form>
    </el-dialog>
  </div>
</template>



<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { userApi } from '../../api/user';
import type { UserInfo, UserQueryParams, PageResult } from '../../types/index';

import { ElMessage } from 'element-plus';
import type { ResponseData } from '../../types/api';
import { Calendar, CircleClose } from '@element-plus/icons-vue';

// 查询参数
const queryParams = ref<UserQueryParams>({
  userId: '',
  userName: '',
  pageNum: 1,
  pageSize: 7
});

// 用户列表数据
const userList = ref<UserInfo[]>([]);
const total = ref(0);
const selectedUserIds = ref<string[]>([]);
const showEditDialog = ref(false);
const currentUserId = ref('');


// 编辑表单数据
interface EditForm {
  userId: string;
  userName: string;
  enrollDate: string;
  userType: string;
  telephone: string;
  email: string;
  address: string;
  remark: string;
}

// 编辑表单错误信息
interface EditErrors {
  userId?: string;
  userName?: string;
  enrollDate?: string;
  userType?: string;
  telephone?: string;
  email?: string;
  address?: string;
}

// 初始化编辑表单
const editForm = ref<EditForm>({
  userId: '',
  userName: '',
  enrollDate: new Date().toISOString().split('T')[0],
  userType: '',
  telephone: '',
  email: '',
  address: '',
  remark: ''
});

const editErrors = ref<EditErrors>({});


// 计算总页数
const totalPages = computed(() => {
  return Math.ceil(total.value / queryParams.value.pageSize) || 1;
});

// 获取用户列表
const fetchUserList = async () => {
  try {
    console.log(queryParams.value);
    const response: ResponseData<PageResult<UserInfo>> = await userApi.getUserList(queryParams.value);
    if(response.code === 0){
      userList.value = response.data.list;
      total.value = response.data.total;
    }

  } catch (error) {
    console.error('获取用户列表失败:', error);
    ElMessage.error('获取用户列表失败，请重试');
  }
};

// 页面加载时获取用户列表
onMounted(() => {
  fetchUserList();
});

// 处理查询
const handleQuery = () => {
  queryParams.value.pageNum = 1; // 重置到第一页
  fetchUserList();
};

// 处理选择变化
const handleSelectionChange = (selection: UserInfo[]) => {
  selectedUserIds.value = selection.map(user => user.userId);
};

// 处理修改按钮点击
const handleEdit = async () => {
  if (selectedUserIds.value.length !== 1) return;
  
  currentUserId.value = selectedUserIds.value[0];
  try {
    const response = await userApi.getUserById(currentUserId.value);

    if (response.code === 0) {
      const user = response.data;
      // 填充编辑表单
      editForm.value = {
        userId: user.userId,
        userName: user.userName,
        enrollDate: user.strEnrollDate || new Date().toISOString().split('T')[0],
        userType: user.userType.toString(),
        telephone: user.telephone,
        email: user.email,
        address: user.address || '',
        remark: user.remark || ''
      };
      showEditDialog.value = true;
      console.log('Dialog should show:', showEditDialog.value);
    }
  } catch (error) {
    console.error('获取用户详情失败:', error);
    ElMessage.error('获取用户信息失败，请重试');
  }
};

// 处理日期变化
const handleEditDateChange = (date: string | null) => {
  if (date) {
    editForm.value.enrollDate = date;
  } else {
    editForm.value.enrollDate = '';
  }
};

// 验证编辑表单
const validateEditForm = (): boolean => {
  const newErrors: EditErrors = {};
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  const phoneRegex = /^1[3-9]\d{9}$/;
  
  if (!editForm.value.userId.trim()) {
    newErrors.userId = '用户ID不能为空';
  }
  
  if (!editForm.value.userName.trim()) {
    newErrors.userName = '用户名不能为空';
  }
  
  if (!editForm.value.enrollDate) {
    newErrors.enrollDate = '请选择注册日期';
  }
  
  if (!editForm.value.userType) {
    newErrors.userType = '请选择用户类型';
  }
  
  if (!editForm.value.telephone) {
    newErrors.telephone = '联系电话不能为空';
  } else if (!phoneRegex.test(editForm.value.telephone)) {
    newErrors.telephone = '请输入有效的手机号码';
  }
  
  if (!editForm.value.email) {
    newErrors.email = '电子邮箱不能为空';
  } else if (!emailRegex.test(editForm.value.email)) {
    newErrors.email = '请输入有效的电子邮箱地址';
  }
  
  editErrors.value = newErrors;
  return Object.keys(newErrors).length === 0;
};

// 处理更新提交
const handleUpdateSubmit = async () => {
  if (validateEditForm()) {
    try {
      const params = { ...editForm.value };
      const response = await userApi.updateUser(params);
      
      if (response.code === 0) {
        ElMessage.success('更新成功');
        showEditDialog.value = false;
        fetchUserList();
      } else {
        ElMessage.error('更新失败：' + (response.message || '未知错误'));
      }
    } catch (error) {
      console.error('更新用户出错:', error);
      ElMessage.error('网络错误，请稍后重试');
    }
  }
};

// 处理删除
const handleDelete = async () => {
  if (selectedUserIds.value.length === 0) {
    ElMessage.warning('请选择要删除的用户');
    return;
  }
  
  try {
    await userApi.deleteUser(selectedUserIds.value);
    ElMessage.success('删除成功');
    // 重新获取列表
    fetchUserList();
    // 清空选择
    selectedUserIds.value = [];
  } catch (error) {
    console.error('删除用户失败:', error);
    ElMessage.error('删除用户失败，请重试');
  }
};

// 上一页
const handlePrevPage = () => {
  if (queryParams.value.pageNum > 1) {
    queryParams.value.pageNum--;
    fetchUserList();
  }
};

// 关闭弹窗时重置表单
const handleDialogClose = () => {
  editErrors.value = {};
  // 可以根据需要重置表单
};

// 下一页
const handleNextPage = () => {
  if (queryParams.value.pageNum < totalPages.value) {
    queryParams.value.pageNum++;
    fetchUserList();
  }
};

// 更新成功后刷新列表
const handleUpdateSuccess = () => {
  fetchUserList();
  // 清空选择（避免修改后仍保持选中状态）
  selectedUserIds.value = [];
};
</script>

<style scoped>

@import '../../assets/ListViewCommon.css';

/* 保留原样式并添加弹窗表单样式 */
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 20px;
}

.register-form {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 10px 0;
}

.form-label {
  width: 90px;
} 

.form-input {
  max-width: 245px;
}

.form-address {
  flex: 1;
  max-width: 670px;
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.3s;
}

.form-textarea {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
}

.error-message {
  margin-left: 100px;
}

.query-label {
  width: 45px;
}

.query-input {
  width: 140px;
}

.user-table {
  width: 100%;
  margin-bottom: 1px;
  border-radius: 6px;
  overflow: hidden;
}

.pagination-container {
  width:930px;
}
</style>