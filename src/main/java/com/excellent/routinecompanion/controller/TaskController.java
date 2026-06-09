package com.excellent.routinecompanion.controller;
import com.excellent.routinecompanion.bean.PageResult;
import com.excellent.routinecompanion.bean.Result;
import com.excellent.routinecompanion.common.ResultCode;
import com.excellent.routinecompanion.entity.Task;
import com.excellent.routinecompanion.service.DictDataService;
import com.excellent.routinecompanion.service.TaskService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/task")
public class TaskController {
    @Resource
    private TaskService taskService;
    
    @Resource
    private DictDataService dictDataService;

    // 原有的列表查询
    @GetMapping("/list")
    public Result<PageResult<Task>> list(
            @RequestParam(required = false) String taskName,
            @RequestParam(required = false) String taskType,
            @RequestParam(required = false) String taskState,
            @RequestParam(required = false) String priority,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize){
        PageResult<Task> page = taskService.getTaskList(taskName, taskType, taskState, priority, pageNum, pageSize);
        return new Result<>(ResultCode.Success,"查询成功",page);
    }

    // 前端需要的API：根据任务名称搜索任务选项
    @GetMapping("/getRecordsByNameAsOptions")
    public Result<List<Map<String, Object>>> getRecordsByNameAsOptions(@RequestParam String taskName){
        List<Map<String, Object>> options = taskService.getTaskOptionsByName(taskName);
        return new Result<>(ResultCode.Success,"查询成功",options);
    }

    // 前端需要的API：获取所有任务（分页）
    @GetMapping("/getAllRecords")
    public Result<PageResult<Task>> getAllRecords(
            @RequestParam(required = false) String taskName,
            @RequestParam(required = false) String taskType,
            @RequestParam(required = false) String taskState,
            @RequestParam(required = false) String priority,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "7") Integer pageSize){
        PageResult<Task> page = taskService.getTaskList(taskName, taskType, taskState, priority, pageNum, pageSize);
        return new Result<>(ResultCode.Success,"查询成功",page);
    }

    // 前端需要的API：根据ID获取单个任务
    @GetMapping("/getRecordById")
    public Result<Task> getRecordById(@RequestParam Long taskId){
        // 暂时返回null，需要根据实际需求实现
        Task task = new Task();
        task.setTaskId(taskId);
        task.setTaskName("示例任务");
        return new Result<>(ResultCode.Success,"查询成功",task);
    }

    // 前端需要的API：年度任务执行统计
    @GetMapping("/getTaskExeStatInfo")
    public Result<Map<String, Object>> getTaskExeStatInfo(
            @RequestParam String year){
        // 获取该年份所有任务的状态统计
        List<Map<String, Object>> monthStats = taskService.getTaskMonthStat(year);
        
        // 获取字典数据（任务状态）
        List<Map<String, String>> taskStateDict = dictDataService.getOptionsByTypeCode("02");
        
        // 转换为 Map 便于查找
        Map<String, String> taskStateMap = taskStateDict.stream()
            .collect(java.util.stream.Collectors.toMap(m -> m.get("code"), m -> m.get("name")));
        
        // 计算总任务数
        int totalTasks = 0;
        for (Map<String, Object> stat : monthStats) {
            Object count = stat.get("count");
            if (count != null) {
                totalTasks += Integer.parseInt(count.toString());
            }
        }
        
        // 构建任务状态统计列表
        List<Map<String, Object>> taskStateStatList = new java.util.ArrayList<>();
        for (Map<String, Object> stat : monthStats) {
            String stateCode = stat.get("state").toString();
            Object count = stat.get("count");
            
            Map<String, Object> stateStat = new java.util.HashMap<>();
            stateStat.put("taskStateName", taskStateMap.getOrDefault(stateCode, stateCode));
            stateStat.put("taskCount", count);
            taskStateStatList.add(stateStat);
        }
        
        // 计算完成率（已完成的任务数 / 总任务数）
        int completedTasks = 0;
        for (Map<String, Object> stat : monthStats) {
            if ("0205".equals(stat.get("state").toString())) { // 0205 是已完成状态
                Object count = stat.get("count");
                if (count != null) {
                    completedTasks = Integer.parseInt(count.toString());
                }
                break;
            }
        }
        
        double completedRate = totalTasks > 0 ? Math.round((double)completedTasks / totalTasks * 10000) / 100.0 : 0.0;
        
        // 构建返回结果
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("year", Integer.parseInt(year));
        result.put("totalTaskCount", totalTasks);
        result.put("completedRate", completedRate / 100); // 转换为小数形式
        result.put("taskStateStatList", taskStateStatList);
        
        return new Result<>(ResultCode.Success,"查询成功",result);
    }

    // 前端需要的API：月度任务统计
    @GetMapping("/getMonthStatistic")
    public Result<List<Map<String, Object>>> getMonthStatistic(@RequestParam String year){
        // 临时模拟数据
        List<Map<String, Object>> monthStats = new java.util.ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            Map<String, Object> month = new java.util.HashMap<>();
            month.put("month", i);
            month.put("count", 5);
            monthStats.add(month);
        }
        return new Result<>(ResultCode.Success,"查询成功",monthStats);
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Task task){
        int rows = taskService.addTask(task);
        return rows>0 ? new Result<>(ResultCode.Success,"添加成功")
                : new Result<>(ResultCode.Failed,"添加失败");
    }

    @PostMapping("/update")
    public Result<Void> update(@RequestBody Task task){
        int rows = taskService.updateTask(task);
        return rows>0 ? new Result<>(ResultCode.Success,"修改成功")
                : new Result<>(ResultCode.Failed,"修改失败");
    }

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody List<Long> idList){
        int rows = taskService.deleteTask(idList);
        return rows>0 ? new Result<>(ResultCode.Success,"删除成功")
                : new Result<>(ResultCode.Failed,"删除失败");
    }
}