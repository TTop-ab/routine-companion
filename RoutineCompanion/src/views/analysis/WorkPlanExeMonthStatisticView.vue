<template>
  <div class="work-plan-month-statistics-container">
    <!-- 标题栏 -->
    <div class="page-title">工作计划完成情况月度统计</div>
    
    <!-- 年份信息展示 -->
    <div class="year-info" v-if="year">
      <span>当前统计年份：{{ year }}</span>
      <el-button 
        type="primary" 
        @click="handleBack"
        class="back-btn"
      >
        返回
      </el-button>
    </div>
    
    <!-- 月度统计数据容器 -->
    <div class="month-stats-container">
      <!-- 每一行包含4个月份数据 -->
      <div class="month-row" v-for="(row, rowIndex) in groupedMonthStats" :key="rowIndex">
        <div class="month-card" v-for="(monthData, monthIndex) in row" :key="monthIndex">
          <!-- 月度概览信息 -->
          <div class="month-summary">
            <div class="summary-item">
              <span class="summary-label">月份：</span>
              <span class="summary-value">{{ monthData.month }}月</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">计划数：</span>
              <span class="summary-value">{{ monthData.totalPlanCount }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">良好率：</span>
              <span class="summary-value">{{ (monthData.goodRate * 100).toFixed(0) }}%</span>
            </div>
          </div>
          
          <!-- 月度计划状态详情表格 -->
          <el-table 
            :data="monthData.planStateStatList" 
            border 
            size="mini"
            class="state-table"
          >
            <el-table-column prop="planStateName" label="计划完成状态" width="120" align="center"></el-table-column>
            <el-table-column prop="planCount" label="数量" width="80" align="center"></el-table-column>
          </el-table>
        </div>
      </div>
    </div>
    
    <!-- 无数据提示 -->
    <div class="no-data" v-if="hasSearched && planExeMonthStatList.length === 0">
      暂无相关月度统计数据
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { request } from '../../utils/request';
import { ElMessage } from 'element-plus';
import type { ResponseData } from '../../types/api';
import { useRoute, useRouter } from 'vue-router';  // 引入useRouter

const route = useRoute();
const router = useRouter();  // 初始化router

// 定义类型
interface PlanStatusStat {
  planStateName: string; // 计划状态名称
  planCount: number; // 该状态的计划数量
}

interface MonthStat {
  month: number; // 月份（1-12）
  totalPlanCount: number; // 当月计划总数
  goodRate: number; // 当月计划良好率
  planStateStatList: PlanStatusStat[]; // 当月计划状态统计列表
}

// 从路由参数获取年份
const year = ref<number | null>(null);

// 月度统计列表
const planExeMonthStatList = ref<MonthStat[]>([]);

// 是否进行过查询
const hasSearched = ref(false);

// 获取月度计划统计数据
const fetchMonthPlanData = async () => {
  if (!year.value) return;
  
  try {
    const response = await request.get<ResponseData<MonthStat[]>>(
      '/workPlan/getMonthStatistic', 
      { year: year.value }
    );
    
    if (response.code === 0) {
      planExeMonthStatList.value = response.data || [];
    } else {
      ElMessage.error(response.message || '获取月度统计数据失败');
      planExeMonthStatList.value = [];
    }
  } catch (error) {
    console.error('获取月度统计数据失败:', error);
    ElMessage.error('获取数据失败');
    planExeMonthStatList.value = [];
  } finally {
    hasSearched.value = true;
  }
};

// 将月度数据按每4个一组进行分组
const groupedMonthStats = computed(() => {
  const groups: MonthStat[][] = [];
  const temp: MonthStat[] = [];
  
  planExeMonthStatList.value.forEach((item, index) => {
    temp.push(item);
    // 每4个元素分一组，或者最后一组不足4个也单独分一组
    if ((index + 1) % 4 === 0 || index === planExeMonthStatList.value.length - 1) {
      groups.push([...temp]);
      temp.length = 0;
    }
  });
  
  return groups;
});

// 返回按钮事件处理
const handleBack = () => {
  router.push({ name: 'workPlanExeStatistic' });  // 跳转到年度统计页面
};

// 页面加载时获取年份参数并查询数据
onMounted(() => {
  const yearParam = route.query.year;
  if (yearParam && !isNaN(Number(yearParam))) {
    year.value = Number(yearParam);
    fetchMonthPlanData();
  } else {
    ElMessage.warning('未获取到有效的年份参数');
  }
});
</script>

<style scoped>
@import '../../assets/ListViewCommon.css';

.year-info {
  font-size: 16px;
  color: #1f2937;
  margin-bottom: 15px;
  padding: 8px 0;
  display: flex;  
  align-items: center;
  gap: 20px;  
}

.back-btn {
  padding: 6px 12px;
}

.month-stats-container {
  width: 100%;
}

.month-row {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
  flex-wrap: wrap;
}

.month-card {
  width: 240px; /* 固定宽度 */
  border: 1px solid #e1e7f5;
  border-radius: 6px;
  overflow: hidden;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.month-summary {
  background-color: #f0f7ff;
  padding: 10px 10px;
  border-bottom: 1px solid #e1e7f5;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.summary-item {
  display: flex;
  align-items: center;
}

.summary-label {
  font-size: 14px;
  color: #4b5563;
  margin-right: 2px;
}

.summary-value {
  font-size: 14px;
  font-weight: 500;
  color: #1f2937;
}

.state-table {
  width: 100% !important;
  margin-bottom: 0 !important;
}

::v-deep .state-table .el-table__header {
  line-height: 30px;
}

::v-deep .state-table .el-table__body td {
  padding: 8px 0;
}

::v-deep .state-table .cell {
  font-size: 13px;
}

/* 响应式调整：屏幕较小时自动调整列数 */
@media (max-width: 1200px) {
  .month-row {
    justify-content: center;
  }
}

@media (max-width: 992px) {
  .month-row {
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .month-card {
    width: 100%;
    max-width: 300px;
  }
}
</style>