<template>
  <div class="work-plan-statistics-container">
    <!-- 标题栏 -->
    <div class="page-title">工作计划完成情况年度统计</div>
    
    <!-- 查询区域 -->
    <div class="query-container">
      <div class="query-item">
        <label class="query-label">年份</label>
        <el-select
          v-model="queryParams.year"
          placeholder="请选择年份"
          class="query-select"
          clearable
        >
          <el-option
            v-for="year in yearOptions"
            :key="year"
            :label="year.toString()"
            :value="year"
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
        type="primary" 
        @click="handleViewMonthDetail" 
        class="query-btn"
        :disabled="!queryParams.year"
      >
        <i class="el-icon-search"></i> 查看月度统计详情
      </el-button>
    </div>
    
    <!-- 年度计划统计概览 -->
    <div class="year-summary" v-if="yearSummary">
      <div class="summary-item">
        <span class="summary-label">年份：</span>
        <span class="summary-value">{{ yearSummary.year }}</span>
      </div>
      <div class="summary-item">
        <span class="summary-label">工作计划数：</span>
        <span class="summary-value">{{ yearSummary.totalPlanCount }}</span>
      </div>
      <div class="summary-item">
        <span class="summary-label">良好率：</span>
        <span class="summary-value">{{ (yearSummary.goodRate * 100).toFixed(0) }}%</span>
      </div>
    </div>
    
    <!-- 计划状态详情表格 -->
    <el-table 
      :data="planStateStatList" 
      border 
      stripe 
      class="month-table"
      v-if="planStateStatList.length > 0"
    >
      <el-table-column prop="planStateName" label="计划完成状态" width="200" align="center"></el-table-column>
      <el-table-column prop="planCount" label="数量" width="200" align="center"></el-table-column>
    </el-table>
    
    <!-- 无数据提示 -->
    <div class="no-data" v-if="!yearSummary && planStateStatList.length === 0 && hasSearched">
      暂无相关数据
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { request } from '../../utils/request';
import { ElMessage } from 'element-plus';
import type { ResponseData } from '../../types/api';
import { useRouter } from 'vue-router';

const router = useRouter();

// 定义类型
interface PlanStatusStat {
  planStateName: string; // 计划完成状态名称
  planCount: number; // 该状态的计划数量
}

interface PlanExeYearStat {
  year: number; // 年份
  totalPlanCount: number; // 工作计划总数
  goodRate: number; // 良好率
  planStateStatList: PlanStatusStat[]; // 计划状态统计列表
}

interface QueryParams {
  year?: number;
}

// 生成年份选项（近10年）
const generateYearOptions = () => {
  const currentYear = new Date().getFullYear();
  const years = [];
  for (let i = 0; i < 10; i++) {
    years.push(currentYear - i);
  }
  return years;
};

// 查询参数
const queryParams = ref<QueryParams>({
  year: new Date().getFullYear() // 默认当前年份
});

// 年份选项
const yearOptions = ref(generateYearOptions());

// 年度计划统计概览
const yearSummary = ref<PlanExeYearStat | null>(null);

// 计划状态列表
const planStateStatList = ref<PlanStatusStat[]>([]);

// 是否进行过查询
const hasSearched = ref(false);

// 获取年度计划统计数据
const fetchYearPlanData = async () => {
  try {
    const response = await request.get<ResponseData<PlanExeYearStat>>('/workPlan/getWorkPlanExeStatInfo', queryParams.value);
    
    if (response.code === 0) {
      yearSummary.value = response.data;
      planStateStatList.value = response.data?.planStateStatList || [];
    } else {
      ElMessage.error(response.message || '获取工作计划统计数据失败');
      yearSummary.value = null;
      planStateStatList.value = [];
    }
  } catch (error) {
    console.error('获取工作计划统计数据失败:', error);
    ElMessage.error('获取数据失败');
    yearSummary.value = null;
    planStateStatList.value = [];
  }
};

// 处理查询
const handleQuery = () => {
  if (!queryParams.value.year) {
    ElMessage.warning('请选择年份');
    return;
  }
  
  hasSearched.value = true;
  fetchYearPlanData();
};

const handleViewMonthDetail = () => {
  if (!queryParams.value.year) {
    ElMessage.warning('请先选择年份');
    return;
  }
  
  // 跳转到月度详情页面，并携带年份参数
  router.push({
    name: 'workPlanExeMonthStatistic', 
    query: {
      year: queryParams.value.year
    }
  });
};

// 页面加载时默认查询当前年份数据
onMounted(() => {
  if (queryParams.value.year) {
    handleQuery();
  }
});
</script>

<style scoped>
@import '../../assets/ListViewCommon.css';

.query-label {
  width: 33px;
}

.query-select {
  width: 180px;
}

.year-summary {
  background-color: #f0f7ff;
  border-radius: 6px;
  padding: 15px;
  margin-bottom: 8px;
  display: flex;
  gap: 30px;
  width: 441px; 
}

.summary-item {
  display: flex;
  align-items: center;
}

.summary-label {
  font-size: 14px;
  color: #4b5563;
  margin-right: 8px;
}

.summary-value {
  font-size: 16px;
  font-weight: 500;
  color: #1f2937;
}

.month-table {
  width: 100%;
  border-radius: 6px;
  overflow: hidden;
}
</style>