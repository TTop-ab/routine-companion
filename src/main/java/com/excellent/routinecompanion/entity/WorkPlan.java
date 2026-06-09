package com.excellent.routinecompanion.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class WorkPlan {
    private Long planId;
    // 用户ID
    private String userId;
    // 所属任务ID
    private Long taskId;
    // 计划内容
    private String content;
    // 开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date beginTime;
    // 开始时间字符串（用于前端显示）
    private String strBeginTime;
    // 结束时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;
    // 结束时间字符串（用于前端显示）
    private String strEndTime;
    // 实际完成时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date completionTime;
    // 实际完成时间字符串（用于前端显示）
    private String strCompletionTime;
    // 耗时小时数
    private Float spendHours;
    // 计划状态
    private String planState;
    // 计划状态名称（用于前端显示）
    private String planStateName;
    // 所属任务名称（用于前端显示）
    private String taskName;
}