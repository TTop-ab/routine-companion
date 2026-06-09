package com.excellent.routinecompanion.controller;

import com.excellent.routinecompanion.bean.Result;
import com.excellent.routinecompanion.common.ResultCode;
import com.excellent.routinecompanion.service.TaskService;
import com.excellent.routinecompanion.service.WorkPlanService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {
    @Resource
    private TaskService taskService;
    @Resource
    private WorkPlanService workPlanService;

    // 任务年度统计
    @GetMapping("/task/year")
    public Result<List<Map<String,Object>>> taskYearStat(@RequestParam String year){
        List<Map<String, Object>> list = taskService.getTaskYearStat(year);
        return new Result<>(ResultCode.Success,"查询成功",list);
    }

    // 任务月度统计
    @GetMapping("/task/month")
    public Result<List<Map<String,Object>>> taskMonthStat(@RequestParam String year){
        List<Map<String, Object>> list = taskService.getTaskMonthStat(year);
        return new Result<>(ResultCode.Success,"查询成功",list);
    }

    // 工作计划年度统计
    @GetMapping("/plan/year")
    public Result<List<Map<String,Object>>> planYearStat(@RequestParam String year){
        List<Map<String, Object>> list = workPlanService.getPlanYearStat(year);
        return new Result<>(ResultCode.Success,"查询成功",list);
    }

    // 工作计划月度统计
    @GetMapping("/plan/month")
    public Result<List<Map<String,Object>>> planMonthStat(@RequestParam String year){
        List<Map<String, Object>> list = workPlanService.getPlanMonthStat(year);
        return new Result<>(ResultCode.Success,"查询成功",list);
    }
}