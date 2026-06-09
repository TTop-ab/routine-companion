package com.excellent.routinecompanion.mapper;

import com.excellent.routinecompanion.entity.Task;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface TaskMapper {
    List<Task> selectTaskList(@Param("taskName") String taskName,
                              @Param("taskType") String taskType,
                              @Param("taskState") String taskState,
                              @Param("priority") String priority);
    int insertTask(Task task);
    int updateTask(Task task);
    int deleteTaskBatch(@Param("idList") List<Long> idList);
    // 年度任务统计
    List<Map<String,Object>> selectTaskStatByYear(@Param("year") String year);
    // 月度任务统计
    List<Map<String,Object>> selectTaskStatByMonth(@Param("year") String year);
}