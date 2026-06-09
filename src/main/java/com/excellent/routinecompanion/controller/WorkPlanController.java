package com.excellent.routinecompanion.controller;
import com.excellent.routinecompanion.bean.PageResult;
import com.excellent.routinecompanion.bean.Result;
import com.excellent.routinecompanion.common.ResultCode;
import com.excellent.routinecompanion.entity.WorkPlan;
import com.excellent.routinecompanion.service.DictDataService;
import com.excellent.routinecompanion.service.WorkPlanService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/workPlan")
public class WorkPlanController {
    @Resource
    private WorkPlanService workPlanService;
    
    @Resource
    private DictDataService dictDataService;

    // 前端需要的API：获取所有工作计划（分页）
    @GetMapping("/getAllRecords")
    public Result<PageResult<WorkPlan>> getAllRecords(
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String taskId,
            @RequestParam(required = false) String planState,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "7") Integer pageSize){
        try {
            System.out.println("获取工作计划列表 - content: " + content + ", taskId: " + taskId + ", planState: " + planState);
            PageResult<WorkPlan> page = workPlanService.getPlanList(content, taskId, planState, pageNum, pageSize);
            System.out.println("查询成功 - total: " + page.getTotal());
            return new Result<>(ResultCode.Success,"查询成功",page);
        } catch (Exception e) {
            System.err.println("获取工作计划列表失败: " + e.getMessage());
            e.printStackTrace();
            return new Result<>(ResultCode.Failed, "查询失败: " + e.getMessage(), null);
        }
    }

    // 前端需要的API：根据ID获取单个工作计划
    @GetMapping("/getRecordById")
    public Result<WorkPlan> getRecordById(@RequestParam Long planId){
        // 暂时返回null，需要根据实际需求实现
        WorkPlan workPlan = new WorkPlan();
        workPlan.setPlanId(planId);
        workPlan.setContent("示例计划内容");
        return new Result<>(ResultCode.Success,"查询成功",workPlan);
    }

    // 前端需要的API：工作计划执行统计
    @GetMapping("/getWorkPlanExeStatInfo")
    public Result<java.util.Map<String, Object>> getWorkPlanExeStatInfo(
            @RequestParam String year){
        // 获取该年份所有工作计划的状态统计
        List<java.util.Map<String, Object>> monthStats = workPlanService.getPlanMonthStat(year);
        
        // 获取字典数据（计划状态）
        List<java.util.Map<String, String>> planStateDict = dictDataService.getOptionsByTypeCode("03");
        
        // 转换为 Map 便于查找
        java.util.Map<String, String> planStateMap = planStateDict.stream()
            .collect(java.util.stream.Collectors.toMap(m -> m.get("code"), m -> m.get("name")));
        
        // 计算总计划数
        int totalPlans = 0;
        for (java.util.Map<String, Object> stat : monthStats) {
            Object count = stat.get("count");
            if (count != null) {
                totalPlans += Integer.parseInt(count.toString());
            }
        }
        
        // 构建计划状态统计列表
        List<java.util.Map<String, Object>> planStateStatList = new java.util.ArrayList<>();
        for (java.util.Map<String, Object> stat : monthStats) {
            String stateCode = stat.get("state").toString();
            Object count = stat.get("count");
            
            java.util.Map<String, Object> stateStat = new java.util.HashMap<>();
            stateStat.put("planStateName", planStateMap.getOrDefault(stateCode, stateCode));
            stateStat.put("planCount", count);
            planStateStatList.add(stateStat);
        }
        
        // 计算良好率（较好+好的计划数 / 总计划数）
        int goodPlans = 0;
        for (java.util.Map<String, Object> stat : monthStats) {
            String stateCode = stat.get("state").toString();
            // 0304=较好, 0305=好
            if ("0304".equals(stateCode) || "0305".equals(stateCode)) {
                Object count = stat.get("count");
                if (count != null) {
                    goodPlans += Integer.parseInt(count.toString());
                }
            }
        }
        
        double goodRate = totalPlans > 0 ? Math.round((double)goodPlans / totalPlans * 10000) / 100.0 : 0.0;
        
        // 构建返回结果
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("year", Integer.parseInt(year));
        result.put("totalPlanCount", totalPlans);
        result.put("goodRate", goodRate / 100); // 转换为小数形式
        result.put("planStateStatList", planStateStatList);
        
        return new Result<>(ResultCode.Success,"查询成功",result);
    }

    // 前端需要的API：月度工作计划统计
    @GetMapping("/getMonthStatistic")
    public Result<List<java.util.Map<String, Object>>> getMonthStatistic(@RequestParam String year){
        // 临时模拟数据
        List<java.util.Map<String, Object>> monthStats = new java.util.ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            java.util.Map<String, Object> month = new java.util.HashMap<>();
            month.put("month", i);
            month.put("count", 8);
            monthStats.add(month);
        }
        return new Result<>(ResultCode.Success,"查询成功",monthStats);
    }
    @GetMapping("/list")
    public Result<PageResult<WorkPlan>> list(
            @RequestParam(required = false) String planContent,
            @RequestParam(required = false) String taskName,
            @RequestParam(required = false) String finishState,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize){
        PageResult<WorkPlan> page = workPlanService.getPlanList(planContent, taskName, finishState, pageNum, pageSize);
        return new Result<>(ResultCode.Success,"查询成功",page);
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody WorkPlan workPlan){
        int rows = workPlanService.addPlan(workPlan);
        return rows>0 ? new Result<>(ResultCode.Success,"添加成功")
                : new Result<>(ResultCode.Failed,"添加失败");
    }

    @PostMapping("/update")
    public Result<Void> update(@RequestBody WorkPlan workPlan){
        int rows = workPlanService.updatePlan(workPlan);
        return rows>0 ? new Result<>(ResultCode.Success,"修改成功")
                : new Result<>(ResultCode.Failed,"修改失败");
    }

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody List<Long> idList){
        int rows = workPlanService.deletePlan(idList);
        return rows>0 ? new Result<>(ResultCode.Success,"删除成功")
                : new Result<>(ResultCode.Failed,"删除失败");
    }
}