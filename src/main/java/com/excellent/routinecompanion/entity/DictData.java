package com.excellent.routinecompanion.entity;

import lombok.Data;

@Data
public class DictData {
    // 编码
    private String code;
    // 名称
    private String name;
    // 类型编码：01任务类型、02任务状态、03计划完成情况、04优先级（对应数据库 typeCode 字段）
    private String typeCode;
    // 类型名称（用于前端显示，需要从 dictdatatype 表查询或代码转换）
    private String typeName;
}