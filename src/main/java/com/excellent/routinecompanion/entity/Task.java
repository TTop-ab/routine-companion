package com.excellent.routinecompanion.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class Task {
    private Long taskId;
    // 用户ID
    private String userId;
    // 任务名称
    private String taskName;
    // 任务类型
    private String taskType;
    // 任务类型名称（用于显示）
    private String taskTypeName;
    // 任务状态
    private String taskState;
    // 任务状态名称（用于显示）
    private String taskStateName;
    // 优先级
    private String priority;
    // 开始日期
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date beginDate;
    // 开始日期字符串（用于显示）
    private String strBeginDate;
    // 截止日期
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endDate;
    // 截止日期字符串（用于显示）
    private String strEndDate;
    // 创建日期
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date createDate;
    // 实际完成日期
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date completedDate;
    // 实际完成日期字符串（用于显示）
    private String strCompletedDate;
}