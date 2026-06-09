package com.excellent.routinecompanion.service;
import com.excellent.routinecompanion.bean.PageResult;
import com.excellent.routinecompanion.entity.Task;
import java.util.List;
import java.util.Map;

public interface TaskService {
    PageResult<Task> getTaskList(String taskName, String taskType, String taskState, String priority, Integer pageNum, Integer pageSize);
    int addTask(Task task);
    int updateTask(Task task);
    int deleteTask(List<Long> idList);
    List<Map<String,Object>> getTaskYearStat(String year);
    List<Map<String,Object>> getTaskMonthStat(String year);
    
    // 根据任务名称搜索任务选项
    List<Map<String, Object>> getTaskOptionsByName(String taskName);
}