package com.excellent.routinecompanion.service.impl;
import com.excellent.routinecompanion.bean.PageResult;
import com.excellent.routinecompanion.entity.DictData;
import com.excellent.routinecompanion.mapper.DictDataMapper;
import com.excellent.routinecompanion.service.DictDataService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DictDataServiceImpl implements DictDataService {
    @Resource
    private DictDataMapper dictDataMapper;

    @Override
    public PageResult<DictData> getDictList(String code, String name, String typeCode, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        Page<DictData> page = (Page<DictData>) dictDataMapper.selectDictList(code, name, typeCode);
        
        // 填充显示字段：根据 typeCode 转换为 typeName
        List<DictData> dictList = page.getResult();
        for (DictData dict : dictList) {
            // 设置 typeName（根据 typeCode 代码转换为名称）
            String typeName = getTypeNameByCode(dict.getTypeCode());
            dict.setTypeName(typeName);
        }
        
        PageResult<DictData> result = new PageResult<>();
        result.setTotal((int)page.getTotal());
        result.setPageNum(page.getPageNum());
        result.setPageSize(page.getPageSize());
        result.setPages(page.getPages());
        result.setList(dictList);
        return result;
    }
    
    /**
     * 根据类型代码获取类型名称
     */
    private String getTypeNameByCode(String typeCode) {
        if (typeCode == null) {
            return "";
        }
        switch (typeCode) {
            case "01":
                return "任务类型";
            case "02":
                return "任务状态";
            case "03":
                return "计划状态";
            case "04":
                return "优先级";
            default:
                return typeCode;
        }
    }

    @Override
    public int addDict(DictData dictData) {
        return dictDataMapper.insertDict(dictData);
    }

    @Override
    public int updateDict(DictData dictData) {
        return dictDataMapper.updateDict(dictData);
    }

    @Override
    public int deleteDict(List<String> codeList) {
        return dictDataMapper.deleteDictBatch(codeList);
    }

    @Override
    public List<Map<String, String>> getOptionsByTypeCode(String typeCode) {
        // 查询指定类型的所有字典数据
        List<DictData> dictList = dictDataMapper.selectDictList(null, null, typeCode);
        
        // 转换为前端需要的格式：[{code: '0301', name: '未完成'}, ...]
        return dictList.stream()
            .map(dict -> {
                Map<String, String> map = new HashMap<>();
                map.put("code", dict.getCode());
                map.put("name", dict.getName());
                return map;
            })
            .collect(Collectors.toList());
    }
}