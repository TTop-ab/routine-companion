<template>
  <div class="task-month-statistics-container">
    <!-- 标题栏 -->
    <div class="page-title">任务完成情况月度统计</div>
    
    <!-- 年份信息展示 -->
    <div class="year-info" v-if="year">
      <span>当前统计年份：{{ year }}</span>
        <el-button 
        type="primary" 
        size="mini" 
        class="back-btn"
        @click="handleBack"
      >
        <i class="el-icon-back"></i> 返回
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
              <span class="summary-label">任务数：</span>
              <span class="summary-value">{{ monthData.totalTaskCount }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">完成率：</span>
              <span class="summary-value">{{ (monthData.completedRate * 100) }}%</span>
            </div>
          </div>
          
          <!-- 月度任务状态详情表格 -->
          <el-table 
            :data="monthData.taskStateStatList" 
            border 
            size="mini"
            class="state-table"
          >
            <el-table-column prop="taskStateName" label="任务状态" width="120" align="center"></el-table-column>
            <el-table-column prop="taskCount" label="任务数" width="80" align="center"></el-table-column>
          </el-table>
        </div>
      </div>
    </div>
    
    <!-- 无数据提示 -->
    <div class="no-data" v-if="hasSearched && taskExeMonthStatList.length === 0">
      暂无相关月度统计数据
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { request } from '../../utils/request';
import { ElMessage } from 'element-plus';
import type { ResponseData } from '../../types/api';
import { useRoute,useRouter } from 'vue-router';

const route = useRoute();
const router = useRouter();

// 定义类型
interface TaskStatusStat {
  taskStateName: string; // 任务状态名称
  taskCount: number; // 该状态的任务数量
}

interface MonthStat {
  month: number; // 月份（1-12）
  totalTaskCount: number; // 当月任务总数
  completedRate: number; // 当月任务完成率
  taskStateStatList: TaskStatusStat[]; // 当月任务状态统计列表
}

// 从路由参数获取年份
const year = ref<number | null>(null);

// 月度统计列表
const taskExeMonthStatList = ref<MonthStat[]>([]);

// 是否进行过查询
const hasSearched = ref(false);

const handleBack = () => {
  router.push({ name: 'taskExeStatistic' }); // 跳转到年度统计页面
};

// 获取月度任务统计数据
const fetchMonthTaskData = async () => {
  if (!year.value) return;
  
  try {
    const response = await request.get<ResponseData<MonthStat[]>>(
      '/task/getMonthStatistic', 
      { year: year.value }
    );
    
    if (response.code === 0) {
      taskExeMonthStatList.value = response.data || [];
    } else {
      ElMessage.error(response.message || '获取月度统计数据失败');
      taskExeMonthStatList.value = [];
    }
  } catch (error) {
    console.error('获取月度统计数据失败:', error);
    ElMessage.error('获取数据失败');
    taskExeMonthStatList.value = [];
  } finally {
    hasSearched.value = true;
  }
};

// 将月度数据按每4个一组进行分组
const groupedMonthStats = computed(() => {
  const groups: MonthStat[][] = [];
  const temp: MonthStat[] = [];
  
  taskExeMonthStatList.value.forEach((item, index) => {
    temp.push(item);
    // 每4个元素分一组，或者最后一组不足4个也单独分一组
    if ((index + 1) % 4 === 0 || index === taskExeMonthStatList.value.length - 1) {
      groups.push([...temp]);
      temp.length = 0;
    }
  });
  
  return groups;
});

// 页面加载时获取年份参数并查询数据
onMounted(() => {
  const yearParam = route.query.year;
  if (yearParam && !isNaN(Number(yearParam))) {
    year.value = Number(yearParam);
    fetchMonthTaskData();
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
  display: flex;  /* 使用flex布局让文字和按钮并排 */
  align-items: center;
  gap: 20px;  /* 文字和按钮之间的间距 */
}

.back-btn {
  padding: 4px 12px;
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
  flex: 1;
  min-width: 220px; /* 减小最小宽度，适应4列布局 */
  max-width: calc(25% - 15px); /* 25%宽度减去间距的分摊值 */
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
  .month-card {
    max-width: calc(33.333% - 14px); /* 3列布局 */
  }
}

@media (max-width: 992px) {
  .month-card {
    max-width: calc(50% - 10px); /* 2列布局 */
  }
}

@media (max-width: 768px) {
  .month-card {
    max-width: 100%; /* 1列布局 */
    min-width: auto;
  }
}
</style>