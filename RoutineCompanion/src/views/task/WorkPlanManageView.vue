<template>
  <div class="plan-manage-container">
    <!-- 标题栏 -->
    <div class="page-title">工作计划管理</div>
    
    <!-- 查询区域 -->
    <div class="query-container">
      <div class="query-item">
        <label class="query-label">计划内容</label>
        <el-input
          v-model="queryParams.content"
          placeholder="请输入计划内容"
          class="query-input"
          clearable
        ></el-input>
      </div>
      <div class="query-item">
        <label class="query-label">所属任务</label>
        <el-select
          v-model="queryParams.taskId"
          placeholder="请选择所属任务"
          class="query-select"
          clearable
          filterable
          remote
          :remote-method="handleTaskRemoteSearch"
          :loading="taskLoading"
        >
          <el-option
            v-for="task in taskList"
            :key="task.taskId"
            :label="task.taskName"
            :value="task.taskId"
          ></el-option>
        </el-select>
      </div>
      <div class="query-item">
        <label class="query-label">完成情况</label>
        <el-select
          v-model="queryParams.planState"
          placeholder="请选择完成情况"
          class="query-select"
          clearable
        >
          <el-option
            v-for="state in planStateList"
            :key="state.code"
            :label="state.name"
            :value="state.code"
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
        :disabled="selectedPlanIds.length !== 1"
        class="edit-btn"
      >
        <i class="el-icon-edit"></i> 修改
      </el-button>
      <el-button 
        type="danger" 
        @click="handleDelete" 
        :disabled="selectedPlanIds.length === 0"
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
      row-key="planId"
    >
      <el-table-column 
        type="selection" 
        width="38"
        :reserve-selection="true"
      ></el-table-column>
      <el-table-column prop="content" label="计划内容" width="300" align="center"></el-table-column>
      <el-table-column prop="taskName" label="所属任务" width="200" align="center"></el-table-column>
      <el-table-column prop="strBeginTime" label="开始时间" width="125" align="center"></el-table-column>
      <el-table-column prop="strEndTime" label="预计完成时间" width="126" align="center"></el-table-column>
      <el-table-column prop="strCompletionTime" label="实际完成时间" width="126" align="center"></el-table-column>
      <el-table-column prop="spendHours" label="小时数" width="60" align="center"></el-table-column>
      <el-table-column prop="planStateName" label="完成情况" width="82" align="center"></el-table-column>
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
      :title="isAdd ? '新增计划' : '修改计划'"
      v-model="showDialog" 
      :width="600"
      @close="handleDialogClose"
    >
      <form @submit.prevent="handleSubmit" class="data-form">
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="content" class="form-label">
                计划内容 <span class="required">*</span>
              </label>
              <input
                type="text"
                id="content"
                v-model="formData.content"
                :class="{'invalid': errors.content}"
                placeholder="请输入计划内容"
                class="form-input"
              >
            </div>
            <span class="error-message">{{ errors.content }}</span>
          </div>
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="taskId" class="form-label">
                所属任务 <span class="required">*</span>
              </label>
              <el-select
                v-model="formData.taskId"
                placeholder="请选择所属任务"
                class="form-select"
                :class="{'invalid': errors.taskId}"
                clearable
                filterable
                remote
                :remote-method="handleTaskRemoteSearch"
                :loading="taskLoading"
              >
                <el-option
                  v-for="task in taskList"
                  :key="task.taskId"
                  :label="task.taskName"
                  :value="task.taskId"
                ></el-option>
              </el-select>
            </div>
            <span class="error-message">{{ errors.taskId }}</span>
          </div>
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="beginTime" class="form-label">
                开始时间 <span class="required">*</span>
              </label>
              <el-date-picker
                v-model="formData.beginTime"
                type="datetime"
                placeholder="选择开始时间"
                class="form-input"
                :class="{'invalid': errors.beginTime}"
                :shortcuts="shortcuts"
              ></el-date-picker>
            </div>
            <span class="error-message">{{ errors.beginTime }}</span>
          </div>
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="endTime" class="form-label">
                截止时间 <span class="required">*</span>
              </label>
              <el-date-picker
                v-model="formData.endTime"
                type="datetime"
                placeholder="选择截止时间"
                class="form-input"
                :class="{'invalid': errors.endTime}"
                :shortcuts="shortcuts"
              ></el-date-picker>
            </div>
            <span class="error-message">{{ errors.endTime }}</span>
          </div>
        </div>
        
        <div class="form-row"  v-if="!isAdd">
          <div class="form-group">
            <div class="inline-group">
              <label for="planState" class="form-label">
                完成情况 <span class="required">*</span>
              </label>
              <el-select
                v-model="formData.planState"
                placeholder="请选择完成情况"
                class="form-select"
                :class="{'invalid': errors.planState}"
                clearable
                @change="handlePlanStateChange"
              >
                <el-option
                  v-for="state in planStateList"
                  :key="state.code"
                  :label="state.name"
                  :value="state.code"
                ></el-option>
              </el-select>
            </div>
            <span class="error-message">{{ errors.planState }}</span>
          </div>
        </div>

                <div class="form-row" v-if="!isAdd">
          <div class="form-group">
            <div class="inline-group">
              <label for="completionTime" class="form-label">
                实际完成时间
              </label>
              <el-date-picker
                v-model="formData.completionTime"
                type="datetime"
                placeholder="选择实际完成时间"
                class="form-input"
                :class="{'invalid': errors.completionTime}"
                :shortcuts="shortcuts"
                :disabled="isCompletionTimeDisabled"
              ></el-date-picker>
            </div>
            <span class="error-message">{{ errors.completionTime }}</span>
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
}

interface PlanType {
  planId: string;
  content: string;
  taskId: string;
  beginTime: string;
  endTime: string;
  spendHours: number;
  planState: string;
  planStateName: string;
  completionTime?: string; 
  strCompletionTime?: string; 
}

interface QueryParams {
  pageNum: number;
  pageSize: number;
  content?: string;
  taskId: string;
  planState?: string;
}

interface FormData {
  planId?: string;
  content: string;
  taskId: string;
  beginTime: string;
  endTime: string;
  planState: string;
  completionTime?: string;
}

interface Errors {
  content?: string;
  taskId: string;
  beginTime?: string;
  endTime?: string;
  planState?: string;
  completionTime?: string;
}

// 查询参数
const queryParams = ref<QueryParams>({
  pageNum: 1,
  pageSize: 7,
  content: '',
  taskId: '',
  planState: ''
});

// 完成情况下拉列表数据
const planStateList = ref<OptionType[]>([]);
// 任务列表数据
const taskList = ref<TaskType[]>([]);
const taskLoading = ref(false);

// 数据列表
const dataList = ref<PlanType[]>([]);
const total = ref(0);
const selectedPlanIds = ref<string[]>([]);
const showDialog = ref(false);
const isAdd = ref(true);

// 表单数据
const formData = ref<FormData>({
  content: '',
  taskId: '',
  beginTime: '',
  endTime: '',
  planState: '',
  completionTime: ''
});

const shortcuts = [
  {
    text: '今天',
    value: new Date(),
  },
  {
    text: '昨天',
    value: () => {
      const date = new Date()
      date.setTime(date.getTime() - 3600 * 1000 * 24)
      return date
    },
  },
  {
    text: '上周',
    value: () => {
      const date = new Date()
      date.setTime(date.getTime() - 3600 * 1000 * 24 * 7)
      return date
    },
  },
]

// 表单错误信息
const errors = ref<Errors>({});

// 计算总页数
const totalPages = computed(() => {
  return Math.ceil(total.value / queryParams.value.pageSize) || 1;
});

// 判断实际完成时间是否禁用
const isCompletionTimeDisabled = computed(() => {
  return formData.value.planState === '0301';
});


// 获取完成情况下拉列表数据
const fetchPlanStateList = async () => {
  try {
    const response = await request.get<OptionType[]>('/dictionary/getRecordsAsOptions?typeCode=03'); 
    planStateList.value = response.data || [];
  } catch (error) {
    console.error('获取完成情况列表失败:', error);
    ElMessage.error('获取完成情况数据失败');
  }
};


// 远程搜索任务
const handleTaskRemoteSearch = async (query: string) => {
  if (!query) {
    taskList.value = [];
    return;
  }
  
  taskLoading.value = true;
  try {
    const response = await request.get<TaskType[]>(`/task/getRecordsByNameAsOptions?taskName=${query}`);
    taskList.value = response.data || [];
  } catch (error) {
    console.error('搜索任务失败:', error);
    ElMessage.error('搜索任务失败');
  } finally {
    taskLoading.value = false;
  }
};

// 获取数据列表
const fetchDataList = async () => {
  try {
    const response = await request.get<PageResult<PlanType>>('/workPlan/getAllRecords', queryParams.value);
    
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
  fetchPlanStateList();
  fetchDataList();
});

// 处理选择变化
const handleSelectionChange = (selection: PlanType[]) => {
  selectedPlanIds.value = selection.map(item => item.planId);
};

// 处理新增按钮点击
const handleAdd = () => {
  isAdd.value = true;
  // 重置表单
  formData.value = {
    content: '',
    taskId: '',
    beginTime: '',
    endTime: '',
    planState: '',
    completionTime: ''
  };
  errors.value = {};
  showDialog.value = true;
};

// 处理完成情况变化
const handlePlanStateChange = () => {
  // 当完成情况变为“未完成”时清空实际完成时间
  if (formData.value.planState === '0301') {
    formData.value.completionTime = '';
  }
};

// 处理修改按钮点击
const handleEdit = async () => {
  if (selectedPlanIds.value.length !== 1) return;
  
  const currentId = selectedPlanIds.value[0];
  try {
    const response = await request.get<PlanType>(`/workPlan/getRecordById?planId=${currentId}`);

    if (response.code === 0) {
      const data = response.data;
      // 填充表单
      formData.value = {
        planId: data.planId,
        content: data.content,
        taskId: data.taskId,
        beginTime: data.beginTime,
        endTime: data.endTime,
        planState: data.planState,
        completionTime: data.completionTime
      };

      const taskExists = taskList.value.some(task => task.taskId === data.taskId);
      if (!taskExists && data.taskId) {
        // 补充加载指定ID的任务数据（需要后端支持根据ID查询任务）
        const taskResponse = await request.get<TaskType[]>(`/task/getRecordByIdAsOption?taskId=${data.taskId}`);
        if (taskResponse.data && taskResponse.data.length) {
          taskList.value = [...taskList.value, ...taskResponse.data];
        }
      }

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
  
  if (!formData.value.content.trim()) {
    newErrors.content = '计划内容不能为空';
  }
  
  
  // if (!formData.value.taskId) {
  //   newErrors.taskId = '请选择所属任务';
  // }
  
  if (!formData.value.beginTime) {
    newErrors.beginTime = '请选择开始时间';
  }
  
  if (!formData.value.endTime) {
    newErrors.endTime = '请选择截止时间';
  } else if (formData.value.beginTime && formData.value.endTime && formData.value.beginTime > formData.value.endTime) {
    newErrors.endTime = '截止时间不能早于开始时间';
  }
  
  if (!isAdd.value && !formData.value.planState) {
    newErrors.planState = '请选择完成情况';
  }

    // 当完成情况不是未完成时，验证实际完成时间
  if (!isAdd.value && formData.value.planState !== '0301' && !formData.value.completionTime) {
    newErrors.completionTime = '请选择实际完成时间';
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
      
      // 格式化日期函数
      const formatDate = (date: any) => {
        if (!date) return null;
        if (typeof date === 'string') return date;
        // Date 对象转换为字符串
        const d = new Date(date);
        const year = d.getFullYear();
        const month = String(d.getMonth() + 1).padStart(2, '0');
        const day = String(d.getDate()).padStart(2, '0');
        const hours = String(d.getHours()).padStart(2, '0');
        const minutes = String(d.getMinutes()).padStart(2, '0');
        const seconds = String(d.getSeconds()).padStart(2, '0');
        return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
      };
      
      // 计算小时数函数
      const calculateSpendHours = (beginTime: any, endTime: any): number => {
        if (!beginTime || !endTime) return 0.0;
        const begin = new Date(beginTime);
        const end = new Date(endTime);
        const diffMs = end.getTime() - begin.getTime();
        const hours = diffMs / (1000 * 60 * 60); // 转换为小时
        return Math.round(hours * 10) / 10; // 保留一位小数
      };
      
      if (isAdd.value) {
        // 新增操作
        const submitData = {
          ...formData.value,
          userId: userId,
          taskId: formData.value.taskId ? Number(formData.value.taskId) : null,
          beginTime: formatDate(formData.value.beginTime),
          endTime: formatDate(formData.value.endTime),
          completionTime: formData.value.completionTime ? formatDate(formData.value.completionTime) : null,
          spendHours: calculateSpendHours(formData.value.beginTime, formData.value.endTime), // 自动计算耗时
          planState: formData.value.planState || '0301' // 默认未完成
        };
        const response = await request.post<ResponseData>('/workPlan/add', submitData);
        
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
          beginTime: formatDate(formData.value.beginTime),
          endTime: formatDate(formData.value.endTime),
          completionTime: formData.value.completionTime ? formatDate(formData.value.completionTime) : null,
          spendHours: calculateSpendHours(formData.value.beginTime, formData.value.endTime) // 自动计算耗时
        };
        const response = await request.post<ResponseData>('/workPlan/update', submitData);
        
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
  if (selectedPlanIds.value.length === 0) {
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
      const response = await request.post<ResponseData>('/workPlan/delete', selectedPlanIds.value);
      
      if (response.code === 0) {
        ElMessage.success('删除成功');
        fetchDataList();
        selectedPlanIds.value = [];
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

.plan-manage-container {
  padding: 20px;
}

.query-container {
  gap: 2px;
}

/* 查询区域特有样式 */
.query-label {
  width: 58px;
}

.query-input {
  width: 140px;
}

.query-select {
  width: 180px;
}



/* 分页容器特有样式 */
.pagination-container {
  width: 1058px;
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