<template>
  <div class="type-manage-container">
    <!-- 标题栏 -->
    <div class="page-title">字典数据管理</div>
    
    <!-- 查询区域 -->
    <div class="query-container">
      <div class="query-item">
        <label class="query-label">编码</label>
        <el-input
          v-model="queryParams.code"
          placeholder="请输入编码"
          class="query-input"
          clearable
        ></el-input>
      </div>
      <div class="query-item">
        <label class="query-label">名称</label>
        <el-input
          v-model="queryParams.name"
          placeholder="请输入名称"
          class="query-input"
          clearable
        ></el-input>
      </div>
      <div class="query-item">
        <label class="query-label">类型</label>
        <el-select
          v-model="queryParams.typeCode"
          placeholder="请选择类型"
          class="query-select"
          clearable
        >
          <el-option
            v-for="type in typeList"
            :key="type.typeCode"
            :label="`${type.typeName}(${type.typeCode})`"
            :value="type.typeCode"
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
        :disabled="selectedCodes.length !== 1"
        class="edit-btn"
      >
        <i class="el-icon-edit"></i> 修改
      </el-button>
      <el-button 
        type="danger" 
        @click="handleDelete" 
        :disabled="selectedCodes.length === 0"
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
      row-key="code"
    >
      <el-table-column 
        type="selection" 
        width="38"
        :reserve-selection="true"
      ></el-table-column>
      <el-table-column prop="typeCode" label="类型编码" width="200" align="center"></el-table-column>
      <el-table-column prop="typeName" label="类型名称" width="200" align="center"></el-table-column>
      <el-table-column prop="code" label="编码" width="200" align="center"></el-table-column>
      <el-table-column prop="name" label="名称" width="200" align="center"></el-table-column>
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
      :title="isAdd ? '新增字典数据' : '修改字典数据'"
      v-model="showDialog" 
      :width="600"
      @close="handleDialogClose"
    >
      <form @submit.prevent="handleSubmit" class="data-form">
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="code" class="form-label">
                编码 <span class="required">*</span>
              </label>
              <input
                type="text"
                id="code"
                v-model="formData.code"
                :class="{'invalid': errors.code}"
                placeholder="请输入编码"
                class="form-input"
                :readonly="!isAdd"  
              >
            </div>
            <span class="error-message">{{ errors.code }}</span>
          </div>
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="name" class="form-label">
                名称 <span class="required">*</span>
              </label>
              <input
                type="text"
                id="name"
                v-model="formData.name"
                :class="{'invalid': errors.name}"
                placeholder="请输入名称"
                class="form-input"
              >
            </div>
            <span class="error-message">{{ errors.name }}</span>
          </div>
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <div class="inline-group">
              <label for="typeCode" class="form-label">
                类型 <span class="required">*</span>
              </label>
              <el-select
                v-model="formData.typeCode"
                placeholder="请选择类型"
                class="form-select"
                clearable
              >
                <el-option
                  v-for="type in typeList"
                  :key="type.typeCode"
                  :label="`${type.typeName}(${type.typeCode})`"
                  :value="type.typeCode"
                ></el-option>
              </el-select>
            </div>
            <span class="error-message">{{ errors.typeCode }}</span>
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
interface TypeOption {
  typeCode: string;
  typeName: string;
}

interface DataType {
  code: string;
  name: string;
  typeCode: string;
  typeName: string;
}

interface QueryParams {
  pageNum: number;
  pageSize: number;
  code?: string;
  name?: string;
  typeCode?: string;
}

interface FormData {
  code: string;
  name: string;
  typeCode: string;
}

interface Errors {
  code?: string;
  name?: string;
  typeCode?: string;
}

// 查询参数
const queryParams = ref<QueryParams>({
  pageNum: 1,
  pageSize: 7,
  code: '',
  name: '',
  typeCode: ''
});

// 类型下拉列表数据
const typeList = ref<TypeOption[]>([]);

// 数据列表
const dataList = ref<DataType[]>([]);
const total = ref(0);
const selectedCodes = ref<string[]>([]);
const showDialog = ref(false);
const isAdd = ref(true);

// 表单数据
const formData = ref<FormData>({
  code: '',
  name: '',
  typeCode: ''
});

// 表单错误信息
const errors = ref<Errors>({});

// 计算总页数
const totalPages = computed(() => {
  return Math.ceil(total.value / queryParams.value.pageSize) || 1;
});

// 获取类型下拉列表数据
const fetchTypeList = async () => {
  try {
    const response = await request.get<TypeOption[]>('/dictDataType/getAllRecords'); 
    typeList.value = response.data || [];
  } catch (error) {
    console.error('获取类型列表失败:', error);
    ElMessage.error('获取类型数据失败');
  }
};

// 获取数据列表
const fetchDataList = async () => {
  try {
    const response = await request.get<PageResult<DataType>>('/dictionary/getAllRecords', queryParams.value);
    
    console.log('API响应:', response);
    if (response.code === 0) {
      console.log('数据列表:', response.data.list);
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
  fetchTypeList();
  fetchDataList();
});

// 处理选择变化
const handleSelectionChange = (selection: DataType[]) => {
  selectedCodes.value = selection.map(item => item.code);
};

// 处理新增按钮点击
const handleAdd = () => {
  isAdd.value = true;
  // 重置表单
  formData.value = {
    code: '',
    name: '',
    typeCode: ''
  };
  errors.value = {};
  showDialog.value = true;
};

// 处理修改按钮点击
const handleEdit = async () => {
  if (selectedCodes.value.length !== 1) return;
  
  const currentCode = selectedCodes.value[0];
  try {
    const response = await request.get<DataType>(`/dictionary/getRecordById?code=${currentCode}`);

    if (response.code === 0) {
      const data = response.data;
      // 填充表单
      formData.value = {
        code: data.code,
        name: data.name,
        typeCode: data.typeCode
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
  
  if (!formData.value.code.trim()) {
    newErrors.code = '编码不能为空';
  }
  
  if (!formData.value.name.trim()) {
    newErrors.name = '名称不能为空';
  }
  
  if (!formData.value.typeCode) {
    newErrors.typeCode = '请选择类型';
  }
  
  errors.value = newErrors;
  return Object.keys(newErrors).length === 0;
};

// 处理提交
const handleSubmit = async () => {
  if (validateForm()) {
    try {
      if (isAdd.value) {
        // 新增操作
        const response = await request.post<ResponseData>('/dictionary/add', formData.value);
        
        if (response.code === 0) {
          ElMessage.success('新增成功');
          showDialog.value = false;
          fetchDataList();
        } else {
          ElMessage.error('新增失败：' + (response.message || '未知错误'));
        }
      } else {
        // 修改操作
        const response = await request.post<ResponseData>('/dictionary/update', formData.value);
        
        if (response.code === 0) {
          ElMessage.success('修改成功');
          showDialog.value = false;
          fetchDataList();
        } else {
          ElMessage.error('修改失败：' + (response.message || '未知错误'));
        }
      }
    } catch (error) {
      console.error('提交失败:', error);
    }
  }
};

// 处理删除
const handleDelete = async () => {
  if (selectedCodes.value.length === 0) {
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
      const response = await request.post<ResponseData>('/dictionary/delete', selectedCodes.value);
      
      if (response.code === 0) {
        ElMessage.success('删除成功');
        fetchDataList();
        selectedCodes.value = [];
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

.type-manage-container {
  padding: 20px;
}

.query-container {
  gap: 2px;
}

/* 查询区域特有样式 */
.query-label {
  width: 30px;
}

.query-input {
  width: 120px;
}

.query-select {
  width: 150px;
}


/* 分页容器特有样式 */
.pagination-container {
  width: 841px;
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