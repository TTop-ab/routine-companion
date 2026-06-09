package com.excellent.routinecompanion.service.impl;
import com.excellent.routinecompanion.bean.PageResult;
import com.excellent.routinecompanion.entity.WorkPlan;
import com.excellent.routinecompanion.mapper.WorkPlanMapper;
import com.excellent.routinecompanion.service.DictDataService;
import com.excellent.routinecompanion.service.WorkPlanService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WorkPlanServiceImpl implements WorkPlanService {
    @Resource
    private WorkPlanMapper workPlanMapper;
    
    @Resource
    private DictDataService dictDataService;
    
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    public PageResult<WorkPlan> getPlanList(String planContent, String taskName, String finishState, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        // 注意：Mapper 接口定义的参数名是 planContent, taskName, finishState
        // XML 中使用的也是这些参数名
        Page<WorkPlan> page = (Page<WorkPlan>) workPlanMapper.selectPlanList(planContent, taskName, finishState);
        
        // 获取字典数据（计划状态）
        List<Map<String, String>> planStateDict = dictDataService.getOptionsByTypeCode("03");
        
        // 转换为 Map 便于查找
        Map<String, String> planStateMap = planStateDict.stream()
            .collect(Collectors.toMap(m -> m.get("code"), m -> m.get("name")));
        
        // 填充显示字段：格式化日期和转换状态名称
        List<WorkPlan> plans = page.getResult();
        for (WorkPlan plan : plans) {
            // 格式化开始时间
            if (plan.getBeginTime() != null) {
                plan.setStrBeginTime(dateFormat.format(plan.getBeginTime()));
            }
            // 格式化结束时间
            if (plan.getEndTime() != null) {
                plan.setStrEndTime(dateFormat.format(plan.getEndTime()));
            }
            // 格式化实际完成时间
            if (plan.getCompletionTime() != null) {
                plan.setStrCompletionTime(dateFormat.format(plan.getCompletionTime()));
            }
            // 转换计划状态名称
            if (plan.getPlanState() != null) {
                plan.setPlanStateName(planStateMap.getOrDefault(plan.getPlanState(), plan.getPlanState()));
            }
        }
        
        PageResult<WorkPlan> result = new PageResult<>();
        result.setTotal((int)page.getTotal());
        result.setPageNum(page.getPageNum());
        result.setPageSize(page.getPageSize());
        result.setPages(page.getPages());
        result.setList(plans);
        return result;
    }

    @Override
    public int addPlan(WorkPlan workPlan) {
        // 设置默认值
        if (workPlan.getUserId() == null || workPlan.getUserId().isEmpty()) {
            workPlan.setUserId("admin"); // 默认用户ID，实际应从登录信息中获取
        }
        return workPlanMapper.insertPlan(workPlan);
    }

    @Override
    public int updatePlan(WorkPlan workPlan) {
        return workPlanMapper.updatePlan(workPlan);
    }

    @Override
    public int deletePlan(List<Long> idList) {
        return workPlanMapper.deletePlanBatch(idList);
    }

    @Override
    public List<Map<String, Object>> getPlanYearStat(String year) {
        return workPlanMapper.selectPlanStatByYear(year);
    }

    @Override
    public List<Map<String, Object>> getPlanMonthStat(String year) {
        return workPlanMapper.selectPlanStatByMonth(year);
    }
}
