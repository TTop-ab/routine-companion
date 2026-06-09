package com.excellent.routinecompanion.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class User {
    // 用户ID(主键)
    private String userId;
    // 用户名
    private String userName;
    // 密码
    private String password;
    // 部门ID
    private String deptId;
    // 入职日期
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date enrollDate;
    // 注册日期字符串（用于前端显示）
    private String strEnrollDate;
    // 用户类型：管理员/客户
    private String userType;
    // 联系电话
    private String telephone;
    // 电子邮箱
    private String email;
    // 联系地址
    private String address;
    // 备注
    private String remark;
}