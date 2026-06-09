package com.excellent.routinecompanion.service.impl;
import com.excellent.routinecompanion.bean.PageResult;
import com.excellent.routinecompanion.entity.Task;
import com.excellent.routinecompanion.mapper.TaskMapper;
import com.excellent.routinecompanion.service.DictDataService;
import com.excellent.routinecompanion.service.TaskService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl implements TaskService {
    @Resource
    private TaskMapper taskMapper;
    
    @Resource
    private DictDataService dictDataService;
    
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    @Override
    public PageResult<Task> getTaskList(String taskName, String taskType, String taskState, String priority, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        Page<Task> page = (Page<Task>) taskMapper.selectTaskList(taskName, taskType, taskState, priority);
        
        // 获取字典数据
        List<Map<String, String>> taskTypeDict = dictDataService.getOptionsByTypeCode("01");
        List<Map<String, String>> taskStateDict = dictDataService.getOptionsByTypeCode("02");
        
        // 转换为 Map 便于查找
        Map<String, String> taskTypeMap = taskTypeDict.stream()
            .collect(Collectors.toMap(m -> m.get("code"), m -> m.get("name")));
        Map<String, String> taskStateMap = taskStateDict.stream()
            .collect(Collectors.toMap(m -> m.get("code"), m -> m.get("name")));
        
        // 填充显示字段
        List<Task> tasks = page.getResult();
        for (Task task : tasks) {
            // 设置任务类型名称
            if (task.getTaskType() != null) {
                task.setTaskTypeName(taskTypeMap.getOrDefault(task.getTaskType(), task.getTaskType()));
            }
            
            // 设置任务状态名称
            if (task.getTaskState() != null) {
                task.setTaskStateName(taskStateMap.getOrDefault(task.getTaskState(), task.getTaskState()));
            }
            
            // 格式化日期
            if (task.getBeginDate() != null) {
                task.setStrBeginDate(dateFormat.format(task.getBeginDate()));
            }
            if (task.getEndDate() != null) {
                task.setStrEndDate(dateFormat.format(task.getEndDate()));
            }
            if (task.getCompletedDate() != null) {
                task.setStrCompletedDate(dateFormat.format(task.getCompletedDate()));
            }
        }
        
        PageResult<Task> result = new PageResult<>();
        result.setTotal((int)page.getTotal());
        result.setPageNum(page.getPageNum());
        result.setPageSize(page.getPageSize());
        result.setPages(page.getPages());
        result.setList(tasks);
        return result;
    }

    @Override
    public int addTask(Task task) {
        // 设置默认值
        if (task.getUserId() == null || task.getUserId().isEmpty()) {
            task.setUserId("admin"); // 默认用户ID，实际应从登录信息中获取
        }
        return taskMapper.insertTask(task);
    }

    @Override
    public int updateTask(Task task) {
        return taskMapper.updateTask(task);
    }

    @Override
    public int deleteTask(List<Long> idList) {
        return taskMapper.deleteTaskBatch(idList);
    }

    @Override
    public List<Map<String, Object>> getTaskYearStat(String year) {
        return taskMapper.selectTaskStatByYear(year);
    }

    @Override
    public List<Map<String, Object>> getTaskMonthStat(String year) {
        return taskMapper.selectTaskStatByMonth(year);
    }

    @Override
    public List<Map<String, Object>> getTaskOptionsByName(String taskName) {
        // 根据任务名称模糊查询任务
        List<Task> tasks = taskMapper.selectTaskList(taskName, null, null, null);
        
        // 转换为前端需要的格式：[{taskId: '1', taskName: '任务名称'}, ...]
        return tasks.stream()
            .map(task -> {
                Map<String, Object> map = new HashMap<>();
                map.put("taskId", task.getTaskId());
                map.put("taskName", task.getTaskName());
                return map;
            })
            .collect(Collectors.toList());
    }
}
