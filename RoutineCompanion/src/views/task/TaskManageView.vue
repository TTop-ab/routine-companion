<template>
  <div class="task-manage-container">
    <!-- 标题栏 -->
    <div class="page-title">任务管理</div>
    
    <!-- 查询区域 -->
    <div class="query-container">
      <div class="query-item">
        <label class="query-label">任务名称</label>
        <el-input
          v-model="queryParams.taskName"
          placeholder="请输入任务名称"
          class="query-input"
          clearable
        ></el-input>
      </div>
      <div class="query-item">
        <label class="query-label">任务类型</label>
        <el-select
          v-model="queryParams.taskType"
          placeholder="请选择任务类型"
          class="query-select"
          clearable
        >
          <el-option
            v-for="type in taskTypeList"
            :key="type.code"
            :label="type.name"
            :value="type.code"
          ></el-option>
        </el-select>
      </div>
      <div class="query-item">
        <label class="query-label">任务状态</label>
        <el-select
          v-model="queryParams.taskState"
          placeholder="请选择任务状态"
          class="query-select"
          clearable
        >
          <el-option
            v-for="state in taskStateList"
            :key="state.code"
            :label="state.name"
            :value="state.code"
          ></el-option>
        </el-select>
      </div>
      <div class="query-item">
        <label class="query-label">优先级</label>
        <el-select
          v-model="queryParams.priority"
          placeholder="请选择优先级"
          class="query-select"
          clearable
        >
          <el-option
            v-for="priority in priorityList"
            :key="priority.code"
            :label="priority.name"
            :value="priority.code"
          ></el-option>
        </el-select>
      </div>
      <el-button 
        type="primary" 
        @click="handleQuery" 
        class="query-btn"
      >
        <i class="el-icon-search"></i> 查询
      </el-button>
      <el-button 
        type="success" 
        @click="handleAdd" 
        class="add-btn"
      >
        <i class="el-icon-plus"></i> 新增
      </el-button>
      <el-button 
        type="warning" 
        @click="handleEdit" 
        :disabled="selectedTaskIds.length !== 1"
        class="edit-btn"
      >
        <i class="el-icon-edit"></i> 修改
      </el-button>
      <el-button 
        type="danger" 
        @click="handleDelete" 
        :disabled="selectedTaskIds.length === 0"
        class="delete-btn"
      >
        <i class="el-icon-delete"></i> 删除
      </el-button>
    </div>
    
    <!-- 列表展示区 -->
    <el-table 
      :data="dataList" 
      border 
      stripe 
      class="data-table"
      @selection-change="handleSelectionChange"
      row-key="taskId"
    >
      <el-table-column 
        type="selection" 
        width="38"
        :reserve-selection="true"
      ></el-table-column>
      <el-table-column prop="taskName" label="任务名称" width="310" align="center"></el-table-column>
      <el-table-column prop="taskTypeName" label="任务类型" width="100" align="center"></el-table-column>
      <el-table-column prop="priority" label="优先级" width="60" align="center"></el-table-column>
      <el-table-column prop="strBeginDate" label="开始日期" width="120" align="center"></el-table-column>
      <el-table-column prop="strEndDate" label="截止日期" width="120" align="center"></el-table-column>
      <el-table-column prop="strCompletedDate" label="实际完成日期" width="120" align="center"></el-table-column>
      <el-table-column prop="taskStateName" label="任务状态" width="100" align="center"></el-table-column>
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
    
    <!-- 新增/修改弹窗 -->
    <el-dialog 
      :title="isAdd ? '新增任务' : '修改任务'"
      v-model="showDialog" 
      :width="600"
      @close="handleDialogClose"
    >
      <form @submit.prevent="handleSubmit" class="data-form">
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="taskName" class="form-label">
                任务名称 <span class="required">*</span>
              </label>
              <input
                type="text"
                id="taskName"
                v-model="formData.taskName"
                :class="{'invalid': errors.taskName}"
                placeholder="请输入任务名称"
                class="form-input"
              >
            </div>
            <span class="error-message">{{ errors.taskName }}</span>
          </div>
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="taskType" class="form-label">
                任务类型 <span class="required">*</span>
              </label>
              <el-select
                v-model="formData.taskType"
                placeholder="请选择任务类型"
                class="form-select"
                clearable
              >
                <el-option
                  v-for="type in taskTypeList"
                  :key="type.code"
                  :label="type.name"
                  :value="type.code"
                ></el-option>
              </el-select>
            </div>
            <span class="error-message">{{ errors.taskType }}</span>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="priority" class="form-label">
                优先级 <span class="required">*</span>
              </label>
              <el-select
                v-model="formData.priority"
                placeholder="请选择优先级"
                class="form-select"
                clearable
              >
                <el-option
                  v-for="priority in priorityList"
                  :key="priority.code"
                  :label="priority.name"
                  :value="priority.code"
                ></el-option>
              </el-select>
            </div>
            <span class="error-message">{{ errors.priority }}</span>
          </div>
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="beginDate" class="form-label">
                开始日期 <span class="required">*</span>
              </label>
              <el-date-picker
                v-model="formData.beginDate"
                type="date"
                placeholder="选择开始日期"
                class="form-input"
                :class="{'invalid': errors.beginDate}"
              ></el-date-picker>
            </div>
            <span class="error-message">{{ errors.beginDate }}</span>
          </div>
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="endDate" class="form-label">
                截止日期 <span class="required">*</span>
              </label>
              <el-date-picker
                v-model="formData.endDate"
                type="date"
                placeholder="选择截止日期"
                class="form-input"
                :class="{'invalid': errors.endDate}"
              ></el-date-picker>
            </div>
            <span class="error-message">{{ errors.endDate }}</span>
          </div>
        </div>

        <div class="form-row" v-if="!isAdd">
          <div class="form-group">
            <div class="inline-group">
              <label for="completedDate" class="form-label">
                实际完成日期
              </label>
              <el-date-picker
                v-model="formData.completedDate"
                type="date"
                placeholder="选择实际完成日期"
                class="form-input"
                :class="{'invalid': errors.completedDate}"
              ></el-date-picker>
            </div>
            <span class="error-message">{{ errors.completedDate }}</span>
          </div>
        </div>

        <div class="form-row" v-if="!isAdd">
          <div class="form-group">
            <div class="inline-group">
              <label for="taskState" class="form-label">
                任务状态 <span class="required">*</span>
              </label>
              <el-select
                v-model="formData.taskState"
                placeholder="请选择任务状态"
                class="form-select"
                clearable
              >
                <el-option
                  v-for="state in taskStateList"
                  :key="state.code"
                  :label="state.name"
                  :value="state.code"
                ></el-option>
              </el-select>
            </div>
            <span class="error-message">{{ errors.taskState }}</span>
          </div>
        </div>
               
        <!-- 按钮区域 -->
        <div class="form-actions">
          <button type="button" class="btn cancel-btn" @click="showDialog = false">取消</button>
          <button type="submit" class="btn submit-btn">{{ isAdd ? '新增' : '保存' }}</button>
        </div>
      </form>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { request } from '../../utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { ResponseData } from '../../types/api';
import type { PageResult } from '../../types/index';

// 定义类型
interface OptionType {
  code: string;
  name: string;
}

interface TaskType {
  taskId: string;
  taskName: string;
  taskType: string;
  taskTypeName: string;
  beginDate: string;
  endDate: string;
  spendHours: number;
  strCompletedDate: string;
  taskState: string;
  taskStateName: string;
  priority: string;  
}

interface QueryParams {
  pageNum: number;
  pageSize: number;
  taskName?: string;
  taskType?: string;
  taskState?: string;
  priority?: string; 
}

interface FormData {
  taskId?: string;
  taskName: string;
  taskType: string;
  beginDate: string;
  endDate: string;
  taskState: string;
  completedDate?: string;
  priority: string;
}

interface Errors {
  taskName?: string;
  taskType?: string;
  beginDate?: string;
  endDate?: string;
  taskState?: string;
  completedDate?: string;
  priority?: string;
}

// 查询参数
const queryParams = ref<QueryParams>({
  pageNum: 1,
  pageSize: 7,
  taskName: '',
  taskType: '',
  taskState: ''
});

// 任务类型下拉列表数据
const taskTypeList = ref<OptionType[]>([]);
// 任务状态下拉列表数据
const taskStateList = ref<OptionType[]>([]);

const priorityList = ref<OptionType[]>([]);

// 数据列表
const dataList = ref<TaskType[]>([]);
const total = ref(0);
const selectedTaskIds = ref<string[]>([]);
const showDialog = ref(false);
const isAdd = ref(true);

// 表单数据
const formData = ref<FormData>({
  taskName: '',
  taskType: '',
  beginDate: '',
  endDate: '',
  taskState: '',
  completedDate: '',
  priority: ''
});

// 表单错误信息
const errors = ref<Errors>({});

// 计算总页数
const totalPages = computed(() => {
  return Math.ceil(total.value / queryParams.value.pageSize) || 1;
});

const fetchPriorityList = async () => {       // 新增
  try {
    const response = await request.get<OptionType[]>('/dictionary/getRecordsAsOptions?typeCode=04'); 
    priorityList.value = response.data || [];
  } catch (error) {
    console.error('获取优先级列表失败:', error);
    ElMessage.error('获取优先级数据失败');
  }
};


// 获取任务类型下拉列表数据
const fetchTaskTypeList = async () => {
  try {
    const response = await request.get<OptionType[]>('/dictionary/getRecordsAsOptions?typeCode=01'); 
    taskTypeList.value = response.data || [];
  } catch (error) {
    console.error('获取任务类型列表失败:', error);
    ElMessage.error('获取任务类型数据失败');
  }
};

// 获取任务状态下拉列表数据
const fetchTaskStateList = async () => {
  try {
    const response = await request.get<OptionType[]>('/dictionary/getRecordsAsOptions?typeCode=02'); 
    taskStateList.value = response.data || [];
  } catch (error) {
    console.error('获取任务状态列表失败:', error);
    ElMessage.error('获取任务状态数据失败');
  }
};

// 获取数据列表
const fetchDataList = async () => {
  try {
    const response = await request.get<PageResult<TaskType>>('/task/getAllRecords', queryParams.value);
    
    if (response.code === 0) {
      dataList.value = response.data.list;
      total.value = response.data.total;
    } else {
      ElMessage.error(response.message || '获取数据失败');
    }
  } catch (error) {
    console.error('获取数据列表失败:', error);
  }
};

// 处理查询
const handleQuery = () => {
  queryParams.value.pageNum = 1; // 重置到第一页
  fetchDataList();
};

// 页面加载时获取数据
onMounted(() => {
  fetchTaskTypeList();
  fetchTaskStateList();
  fetchPriorityList();
  fetchDataList();
});

// 处理选择变化
const handleSelectionChange = (selection: TaskType[]) => {
  selectedTaskIds.value = selection.map(item => item.taskId);
};

// 处理新增按钮点击
const handleAdd = () => {
  isAdd.value = true;
  // 重置表单
  formData.value = {
    taskName: '',
    taskType: '',
    beginDate: '',
    endDate: '',
    taskState: '',
    completedDate: '',
    priority: ''
  };
  errors.value = {};
  showDialog.value = true;
};

// 处理修改按钮点击
const handleEdit = async () => {
  if (selectedTaskIds.value.length !== 1) return;
  
  const currentId = selectedTaskIds.value[0];
  try {
    const response = await request.get<TaskType>(`/task/getRecordById?taskId=${currentId}`);

    if (response.code === 0) {
      const data = response.data;
      // 填充表单
      formData.value = {
        taskId: data.taskId,
        taskName: data.taskName,
        taskType: data.taskType,
        beginDate: data.beginDate,
        endDate: data.endDate,
        taskState: data.taskState,
        completedDate: data.completedDate,
        priority: data.priority, 
      };
      isAdd.value = false;
      showDialog.value = true;
    } else {
      ElMessage.error(response.message || '获取详情失败');
    }
  } catch (error) {
    console.error('获取详情失败:', error);
  }
};

// 验证表单
const validateForm = (): boolean => {
  const newErrors: Errors = {};
  
  if (!formData.value.taskName.trim()) {
    newErrors.taskName = '任务名称不能为空';
  }
  
  if (!formData.value.taskType) {
    newErrors.taskType = '请选择任务类型';
  }

  if (!formData.value.priority) {
    newErrors.priority = '请选择优先级';
  }
  
  if (!formData.value.beginDate) {
    newErrors.beginDate = '请选择开始日期';
  }
  
  if (!formData.value.endDate) {
    newErrors.endDate = '请选择截止日期';
  } else if (formData.value.beginDate && formData.value.endDate && formData.value.beginDate > formData.value.endDate) {
    newErrors.endDate = '截止日期不能早于开始日期';
  }
  
  if (!isAdd.value && !formData.value.taskState) {
    newErrors.taskState = '请选择任务状态';
  }
  
  errors.value = newErrors;
  return Object.keys(newErrors).length === 0;
};

// 处理提交
const handleSubmit = async () => {
  if (validateForm()) {
    try {
      // 从 localStorage 获取当前用户ID
      const savedUser = localStorage.getItem("app_user");
      const userId = savedUser ? JSON.parse(savedUser).userId : 'admin';
      
      // 格式化日期函数（只保留日期部分）
      const formatDate = (date: any) => {
        if (!date) return null;
        if (typeof date === 'string') return date;
        // Date 对象转换为字符串
        const d = new Date(date);
        const year = d.getFullYear();
        const month = String(d.getMonth() + 1).padStart(2, '0');
        const day = String(d.getDate()).padStart(2, '0');
        return `${year}-${month}-${day}`;
      };
      
      if (isAdd.value) {
        // 新增操作
        const submitData = {
          ...formData.value,
          userId: userId,
          beginDate: formatDate(formData.value.beginDate),
          endDate: formatDate(formData.value.endDate),
          completedDate: formData.value.completedDate ? formatDate(formData.value.completedDate) : null,
          taskState: formData.value.taskState || '0201' // 默认未开始
        };
        const response = await request.post<ResponseData>('/task/add', submitData);
        
        if (response.code === 0) {
          ElMessage.success('新增成功');
          showDialog.value = false;
          fetchDataList();
        } else {
          ElMessage.error('新增失败：' + (response.message || '未知错误'));
        }
      } else {
        // 修改操作
        const submitData = {
          ...formData.value,
          beginDate: formatDate(formData.value.beginDate),
          endDate: formatDate(formData.value.endDate),
          completedDate: formData.value.completedDate ? formatDate(formData.value.completedDate) : null
        };
        const response = await request.post<ResponseData>('/task/update', submitData);
        
        if (response.code === 0) {
          ElMessage.success('修改成功');
          showDialog.value = false;
          fetchDataList();
        } else {
          ElMessage.error('修改失败：' + (response.message || '未知错误'));
        }
      }
    } catch (error: any) {
      console.error('提交失败:', error);
      const errorMsg = error.response?.data?.message || error.message || '提交失败，请检查网络连接';
      ElMessage.error(errorMsg);
    }
  }
};

// 处理删除
const handleDelete = async () => {
  if (selectedTaskIds.value.length === 0) {
    ElMessage.warning('请选择要删除的记录');
    return;
  }
  
  try {
    ElMessageBox.confirm(
      '确定要删除选中的记录吗？',
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning' 
      }
    ).then(async () => {
      const response = await request.post<ResponseData>('/task/delete', selectedTaskIds.value);
      
      if (response.code === 0) {
        ElMessage.success('删除成功');
        fetchDataList();
        selectedTaskIds.value = [];
      } else {
        ElMessage.error('删除失败：' + (response.message || '未知错误'));
      }
    });
  } catch (error) {
    console.error('删除失败:', error);
  }
};

// 分页控制
const handlePrevPage = () => {
  if (queryParams.value.pageNum > 1) {
    queryParams.value.pageNum--;
    fetchDataList();
  }
};

const handleNextPage = () => {
  if (queryParams.value.pageNum < totalPages.value) {
    queryParams.value.pageNum++;
    fetchDataList();
  }
};

// 关闭弹窗时重置
const handleDialogClose = () => {
  errors.value = {};
};
</script>

<style scoped>
@import '../../assets/ListViewCommon.css';

.task-manage-container {
  padding: 20px;
}

.query-container {
  gap: 2px;
}

.query-label {
  width: 58px;
}

.query-input {
  width: 140px;
}

.query-select {
  width: 100px;
}


/* 分页容器特有样式 */
.pagination-container {
  width: 1070px;
  padding: 2px 0;
}

/* 表单特有样式 */
.data-form {
  padding: 10px 0;
  gap: 15px;
}

.form-label {
  width: 100px;
}

.form-input, .form-select {
  max-width: 245px;
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
}

.error-message {
  margin-left: 110px;
}
</style>