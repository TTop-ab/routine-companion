package com.excellent.routinecompanion.controller;
import com.excellent.routinecompanion.bean.PageResult;
import com.excellent.routinecompanion.bean.Result;
import com.excellent.routinecompanion.common.ResultCode;
import com.excellent.routinecompanion.entity.DictData;
import com.excellent.routinecompanion.service.DictDataService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dictionary")
public class DictDataController {
    @Resource
    private DictDataService dictDataService;

    // 原有的列表查询
    @GetMapping("/list")
    public Result<PageResult<DictData>> list(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String typeCode,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize){
        PageResult<DictData> page = dictDataService.getDictList(code, name, typeCode, pageNum, pageSize);
        return new Result<>(ResultCode.Success,"查询成功",page);
    }

    // 前端需要的API：根据类型码获取字典选项
    @GetMapping("/getRecordsAsOptions")
    public Result<List<Map<String, String>>> getRecordsAsOptions(@RequestParam String typeCode){
        List<Map<String, String>> options = dictDataService.getOptionsByTypeCode(typeCode);
        return new Result<>(ResultCode.Success,"查询成功",options);
    }

    // 前端需要的API：获取所有字典数据（分页）
    @GetMapping("/getAllRecords")
    public Result<PageResult<DictData>> getAllRecords(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String typeCode,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "7") Integer pageSize){
        PageResult<DictData> page = dictDataService.getDictList(code, name, typeCode, pageNum, pageSize);
        return new Result<>(ResultCode.Success,"查询成功",page);
    }

    // 前端需要的API：根据编码获取单个字典数据
    @GetMapping("/getRecordById")
    public Result<DictData> getRecordById(@RequestParam String code){
        // 暂时返回null，需要根据实际需求实现
        DictData dictData = new DictData();
        dictData.setCode(code);
        dictData.setName("示例名称");
        dictData.setTypeCode("03");
        return new Result<>(ResultCode.Success,"查询成功",dictData);
    }

    // 前端需要的API：更新字典数据
    @PostMapping("/update")
    public Result<Void> update(@RequestBody DictData dictData){
        int rows = dictDataService.updateDict(dictData);
        return rows > 0 ? new Result<>(ResultCode.Success,"修改成功")
                : new Result<>(ResultCode.Failed,"修改失败");
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody DictData dictData){
        int rows = dictDataService.addDict(dictData);
        return rows>0 ? new Result<>(ResultCode.Success,"添加成功")
                : new Result<>(ResultCode.Failed,"添加失败");
    }

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody List<String> codeList){
        int rows = dictDataService.deleteDict(codeList);
        return rows>0 ? new Result<>(ResultCode.Success,"删除成功")
                : new Result<>(ResultCode.Failed,"删除失败");
    }
}