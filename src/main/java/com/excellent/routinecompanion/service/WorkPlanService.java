package com.excellent.routinecompanion.service;
import com.excellent.routinecompanion.bean.PageResult;
import com.excellent.routinecompanion.entity.WorkPlan;
import java.util.List;
import java.util.Map;

public interface WorkPlanService {
    PageResult<WorkPlan> getPlanList(String planContent, String taskName, String finishState, Integer pageNum, Integer pageSize);
    int addPlan(WorkPlan workPlan);
    int updatePlan(WorkPlan workPlan);
    int deletePlan(List<Long> idList);
    List<Map<String,Object>> getPlanYearStat(String year);
    List<Map<String,Object>> getPlanMonthStat(String year);
}