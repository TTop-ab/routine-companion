package com.excellent.routinecompanion.mapper;

import com.excellent.routinecompanion.entity.WorkPlan;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface WorkPlanMapper {
    List<WorkPlan> selectPlanList(@Param("planContent") String planContent,
                                  @Param("taskName") String taskName,
                                  @Param("finishState") String finishState);
    int insertPlan(WorkPlan workPlan);
    int updatePlan(WorkPlan workPlan);
    int deletePlanBatch(@Param("idList") List<Long> idList);
    // 年度工作计划统计
    List<Map<String,Object>> selectPlanStatByYear(@Param("year") String year);
    // 月度工作计划统计
    List<Map<String,Object>> selectPlanStatByMonth(@Param("year") String year);
}