package com.excellent.routinecompanion.controller;

import com.excellent.routinecompanion.bean.Result;
import com.excellent.routinecompanion.common.ResultCode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dictDataType")
public class DictDataTypeController {

    // 前端需要的API：获取所有字典类型
    @GetMapping("/getAllRecords")
    public Result<List<Map<String, String>>> getAllRecords(){
        // 临时模拟数据，实际应该从数据库查询
        List<Map<String, String>> typeList = new ArrayList<>();
        
        Map<String, String> type1 = new HashMap<>();
        type1.put("typeCode", "01");
        type1.put("typeName", "任务类型");
        typeList.add(type1);
        
        Map<String, String> type2 = new HashMap<>();
        type2.put("typeCode", "02");
        type2.put("typeName", "任务状态");
        typeList.add(type2);
        
        Map<String, String> type3 = new HashMap<>();
        type3.put("typeCode", "03");
        type3.put("typeName", "计划状态");
        typeList.add(type3);
        
        Map<String, String> type4 = new HashMap<>();
        type4.put("typeCode", "04");
        type4.put("typeName", "优先级");
        typeList.add(type4);
        
        return new Result<>(ResultCode.Success,"查询成功",typeList);
    }
}
